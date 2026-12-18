package com.campus.pet.service;

import com.campus.pet.common.BizException;
import com.campus.pet.common.Codes;
import com.campus.pet.common.PageResult;
import com.campus.pet.common.Status;
import com.campus.pet.common.UserContext;
import com.campus.pet.dto.ApplicationVO;
import com.campus.pet.dto.DemandReq;
import com.campus.pet.dto.DemandVO;
import com.campus.pet.entity.Application;
import com.campus.pet.entity.Demand;
import com.campus.pet.entity.Pet;
import com.campus.pet.entity.SitterProfile;
import com.campus.pet.entity.User;
import com.campus.pet.repository.ApplicationRepository;
import com.campus.pet.repository.DemandRepository;
import com.campus.pet.repository.PetRepository;
import com.campus.pet.repository.SitterProfileRepository;
import com.campus.pet.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class DemandService {

    private final DemandRepository demandRepository;
    private final PetRepository petRepository;
    private final ApplicationRepository applicationRepository;
    private final SitterProfileRepository sitterProfileRepository;
    private final UserRepository userRepository;
    private final ViewAssembler assembler;

    public DemandService(DemandRepository demandRepository,
                         PetRepository petRepository,
                         ApplicationRepository applicationRepository,
                         SitterProfileRepository sitterProfileRepository,
                         UserRepository userRepository,
                         ViewAssembler assembler) {
        this.demandRepository = demandRepository;
        this.petRepository = petRepository;
        this.applicationRepository = applicationRepository;
        this.sitterProfileRepository = sitterProfileRepository;
        this.userRepository = userRepository;
        this.assembler = assembler;
    }

    @Transactional
    public DemandVO.Item publish(DemandReq.Publish req) {
        Long ownerId = UserContext.requireUserId();
        if (!"OWNER".equals(UserContext.role())) {
            throw new BizException(403, "只有宠物主人可以发布需求");
        }
        Pet pet = petRepository.findByIdAndOwnerId(req.petId(), ownerId)
                .orElseThrow(() -> new BizException(404, "宠物档案不存在或不属于当前账号"));
        if (req.endDate().isBefore(req.startDate())) {
            throw new BizException(400, "结束日期不能早于开始日期");
        }
        long days = ChronoUnit.DAYS.between(req.startDate(), req.endDate()) + 1;
        if (days > 60) {
            throw new BizException(400, "单次需求最长 60 天");
        }
        if (req.startDate().isBefore(LocalDate.now())) {
            throw new BizException(400, "开始日期不能早于今天");
        }

        User owner = userRepository.findById(ownerId).orElseThrow();
        Demand demand = new Demand();
        demand.setDemandNo(Codes.demandNo());
        demand.setOwnerId(ownerId);
        demand.setMode(req.mode());
        demand.setPetId(pet.getId());
        demand.setStartDate(req.startDate());
        demand.setEndDate(req.endDate());
        demand.setUnitPrice(req.unitPrice());
        demand.setRequirements(req.requirements());
        demand.setContactPhone(req.contactPhone() == null || req.contactPhone().isBlank()
                ? owner.getPhone() : req.contactPhone());
        demand.setStatus(Status.DEMAND_PUBLISHED);
        demand.setExpireAt(req.startDate().atTime(23, 59, 59));
        demand = demandRepository.save(demand);
        return assembler.demandItem(demand, ownerId);
    }

    public PageResult<DemandVO.Item> hall(String mode, String species, BigDecimal minPrice, BigDecimal maxPrice,
                                          LocalDate dateFrom, LocalDate dateTo, int page, int size) {
        Long userId = UserContext.requireUserId();
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), clamp(size),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Demand> result = demandRepository.search(
                mode == null ? "" : mode,
                species == null ? "" : species,
                minPrice,
                maxPrice,
                dateFrom,
                dateTo,
                LocalDateTime.now(),
                pageable);
        List<DemandVO.Item> list = result.getContent().stream()
                .map(d -> assembler.demandItem(d, userId))
                .toList();
        return PageResult.of(result.getTotalElements(), list, page, clamp(size));
    }

    public List<DemandVO.Item> mine() {
        Long userId = UserContext.requireUserId();
        return demandRepository.findByOwnerIdOrderByIdDesc(userId).stream()
                .map(d -> assembler.demandItem(d, userId))
                .toList();
    }

    public DemandVO.Detail detail(Long id) {
        Long userId = UserContext.requireUserId();
        String role = UserContext.role();
        Demand demand = demandRepository.findById(id)
                .orElseThrow(() -> new BizException(404, "需求不存在"));
        boolean owner = demand.getOwnerId().equals(userId) || Status.ROLE_ADMIN.equals(role);
        boolean expired = demand.getExpireAt() == null || demand.getExpireAt().isBefore(LocalDateTime.now());

        List<ApplicationVO.Item> applications = owner
                ? applicationRepository.findByDemandIdOrderByCreatedAtAsc(id).stream()
                .map(assembler::applicationItem).toList()
                : List.of();

        ApplicationVO.Item myApplication = null;
        if (Status.ROLE_SITTER.equals(role)) {
            myApplication = applicationRepository.findByDemandIdAndSitterId(id, userId)
                    .map(assembler::applicationItem).orElse(null);
        }

        boolean canApply = Status.ROLE_SITTER.equals(role)
                && Status.DEMAND_PUBLISHED.equals(demand.getStatus())
                && !expired
                && !demand.getOwnerId().equals(userId)
                && myApplication == null
                && sitterProfileRepository.findByUserId(userId)
                .map(p -> Status.VERIFY_APPROVED.equals(p.getVerifyStatus()))
                .orElse(false);

        Pet pet = petRepository.findById(demand.getPetId()).orElse(null);
        return DemandVO.Detail.builder()
                .demand(assembler.demandItem(demand, userId))
                .pet(assembler.petInfo(pet))
                .owner(assembler.userInfo(demand.getOwnerId()))
                .applications(applications)
                .myApplication(myApplication)
                .canApply(canApply)
                .build();
    }

    @Transactional
    public void cancel(Long id) {
        Long userId = UserContext.requireUserId();
        Demand demand = demandRepository.findById(id)
                .orElseThrow(() -> new BizException(404, "需求不存在"));
        if (!demand.getOwnerId().equals(userId)) {
            throw new BizException(403, "无权操作他人的需求");
        }
        if (Status.DEMAND_MATCHED.equals(demand.getStatus())) {
            throw new BizException(409, "需求已选定寄养人，不能直接取消");
        }
        if (Status.DEMAND_CANCELLED.equals(demand.getStatus())) {
            return;
        }
        demand.setStatus(Status.DEMAND_CANCELLED);
        demandRepository.save(demand);
    }

    public void verifySitterAcceptType(Long sitterId, Demand demand) {
        SitterProfile profile = sitterProfileRepository.findByUserId(sitterId)
                .orElseThrow(() -> new BizException(403, "请先提交寄养人认证"));
        Pet pet = petRepository.findById(demand.getPetId()).orElse(null);
        if (pet == null) {
            return;
        }
        String accepted = profile.getAcceptPetTypes();
        if (accepted != null && !accepted.isBlank()
                && !List.of(accepted.split(",")).contains(pet.getSpecies())) {
            throw new BizException(400, "该寄养人未开放接收此类宠物");
        }
    }

    private int clamp(int size) {
        if (size <= 0) {
            return 8;
        }
        return Math.min(size, 50);
    }
}
