package com.campus.pet.service;

import com.campus.pet.common.BizException;
import com.campus.pet.common.Status;
import com.campus.pet.common.UserContext;
import com.campus.pet.dto.ApplicationVO;
import com.campus.pet.dto.OrderVO;
import com.campus.pet.entity.Application;
import com.campus.pet.entity.BoardingOrder;
import com.campus.pet.entity.Demand;
import com.campus.pet.repository.ApplicationRepository;
import com.campus.pet.repository.DemandRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final DemandRepository demandRepository;
    private final DemandService demandService;
    private final SitterService sitterService;
    private final OrderService orderService;
    private final ViewAssembler assembler;

    public ApplicationService(ApplicationRepository applicationRepository,
                              DemandRepository demandRepository,
                              DemandService demandService,
                              SitterService sitterService,
                              OrderService orderService,
                              ViewAssembler assembler) {
        this.applicationRepository = applicationRepository;
        this.demandRepository = demandRepository;
        this.demandService = demandService;
        this.sitterService = sitterService;
        this.orderService = orderService;
        this.assembler = assembler;
    }

    @Transactional
    public ApplicationVO.Item apply(Long demandId, String message) {
        Long sitterId = UserContext.requireUserId();
        if (!Status.ROLE_SITTER.equals(UserContext.role())) {
            throw new BizException(403, "只有寄养人可以申请需求");
        }
        Demand demand = demandRepository.findById(demandId)
                .orElseThrow(() -> new BizException(404, "需求不存在"));
        if (demand.getOwnerId().equals(sitterId)) {
            throw new BizException(400, "不能申请自己发布的需求");
        }
        if (!Status.DEMAND_PUBLISHED.equals(demand.getStatus())) {
            throw new BizException(409, "该需求已被选定或已关闭");
        }
        if (demand.getExpireAt() == null || demand.getExpireAt().isBefore(LocalDateTime.now())) {
            throw new BizException(409, "该需求已截止申请");
        }
        sitterService.requireApproved(sitterId);
        demandService.verifySitterAcceptType(sitterId, demand);

        if (applicationRepository.findByDemandIdAndSitterId(demandId, sitterId).isPresent()) {
            throw new BizException(409, "你已经申请过该需求，请勿重复提交");
        }

        Application application = new Application();
        application.setDemandId(demandId);
        application.setSitterId(sitterId);
        application.setMessage(message);
        application.setStatus(Status.APP_PENDING);
        applicationRepository.save(application);
        return assembler.applicationItem(application);
    }

    public List<ApplicationVO.Item> mine() {
        Long sitterId = UserContext.requireUserId();
        return applicationRepository.findBySitterIdOrderByCreatedAtDesc(sitterId).stream()
                .map(assembler::applicationItem)
                .toList();
    }

    /**
     * 撮合选定：同一事务里完成「条件更新需求状态 -> 选定当前申请 -> 其余拒绝 -> 生成订单」。
     * 条件更新 + uk(demand_id) 双层兜底，防止并发重复选定。
     */
    @Transactional
    public OrderVO.Item select(Long applicationId) {
        Long ownerId = UserContext.requireUserId();
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BizException(404, "申请不存在"));
        Demand demand = demandRepository.findById(application.getDemandId())
                .orElseThrow(() -> new BizException(404, "需求不存在"));
        if (!demand.getOwnerId().equals(ownerId)) {
            throw new BizException(403, "无权选定他人需求的申请");
        }
        if (!Status.DEMAND_PUBLISHED.equals(demand.getStatus())) {
            throw new BizException(409, "该需求已被选定或已关闭");
        }

        int matched = demandRepository.match(demand.getId(), ownerId, LocalDateTime.now());
        if (matched == 0) {
            throw new BizException(409, "该需求已被选定、已过期或已关闭");
        }
        int selected = applicationRepository.markSelected(applicationId);
        if (selected == 0) {
            throw new BizException(409, "该申请已被处理，请刷新后重试");
        }
        applicationRepository.rejectOthers(demand.getId(), applicationId);

        BoardingOrder order = orderService.createByApplication(application, demand);
        return assembler.orderItem(order);
    }
}
