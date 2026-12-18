package com.campus.pet.service;

import com.campus.pet.dto.ApplicationVO;
import com.campus.pet.dto.DemandVO;
import com.campus.pet.dto.OrderVO;
import com.campus.pet.dto.ReviewVO;
import com.campus.pet.entity.AbnormalReport;
import com.campus.pet.entity.Application;
import com.campus.pet.entity.BoardingOrder;
import com.campus.pet.entity.DailyLog;
import com.campus.pet.entity.Demand;
import com.campus.pet.entity.Pet;
import com.campus.pet.entity.Review;
import com.campus.pet.entity.SitterProfile;
import com.campus.pet.entity.User;
import com.campus.pet.repository.ApplicationRepository;
import com.campus.pet.repository.DailyLogRepository;
import com.campus.pet.repository.DemandRepository;
import com.campus.pet.repository.PetRepository;
import com.campus.pet.repository.ReviewRepository;
import com.campus.pet.repository.SitterProfileRepository;
import com.campus.pet.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

/**
 * 统一把实体装配成前端需要的 VO，避免各 Service 重复拼装。
 */
@Component
public class ViewAssembler {

    private final UserRepository userRepository;
    private final PetRepository petRepository;
    private final DemandRepository demandRepository;
    private final SitterProfileRepository sitterProfileRepository;
    private final ApplicationRepository applicationRepository;
    private final ReviewRepository reviewRepository;
    private final DailyLogRepository dailyLogRepository;

    public ViewAssembler(UserRepository userRepository,
                         PetRepository petRepository,
                         DemandRepository demandRepository,
                         SitterProfileRepository sitterProfileRepository,
                         ApplicationRepository applicationRepository,
                         ReviewRepository reviewRepository,
                         DailyLogRepository dailyLogRepository) {
        this.userRepository = userRepository;
        this.petRepository = petRepository;
        this.demandRepository = demandRepository;
        this.sitterProfileRepository = sitterProfileRepository;
        this.applicationRepository = applicationRepository;
        this.reviewRepository = reviewRepository;
        this.dailyLogRepository = dailyLogRepository;
    }

    public String displayName(Long userId) {
        return userRepository.findById(userId)
                .map(u -> u.getNickname() == null || u.getNickname().isBlank() ? u.getUsername() : u.getNickname())
                .orElse("未知用户");
    }

    public DemandVO.UserInfo userInfo(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return null;
        }
        return DemandVO.UserInfo.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .build();
    }

    public DemandVO.PetInfo petInfo(Pet pet) {
        if (pet == null) {
            return null;
        }
        return DemandVO.PetInfo.builder()
                .id(pet.getId())
                .name(pet.getName())
                .species(pet.getSpecies())
                .breed(pet.getBreed())
                .birthday(pet.getBirthday())
                .weight(pet.getWeight())
                .vaccinated(pet.getVaccinated())
                .sterilized(pet.getSterilized())
                .allergy(pet.getAllergy())
                .medicine(pet.getMedicine())
                .personalityTags(pet.getPersonalityTags())
                .avatar(pet.getAvatar())
                .images(pet.getImages())
                .build();
    }

    public DemandVO.Item demandItem(Demand demand, Long currentUserId) {
        User owner = userRepository.findById(demand.getOwnerId()).orElse(null);
        Pet pet = petRepository.findById(demand.getPetId()).orElse(null);
        boolean mine = currentUserId != null && currentUserId.equals(demand.getOwnerId());
        boolean applied = false;
        String myStatus = null;
        if (currentUserId != null) {
            Application application = applicationRepository
                    .findByDemandIdAndSitterId(demand.getId(), currentUserId).orElse(null);
            if (application != null) {
                applied = true;
                myStatus = application.getStatus();
            }
        }
        int days = demand.getStartDate() == null ? 0
                : (int) (demand.getEndDate().toEpochDay() - demand.getStartDate().toEpochDay() + 1);
        BigDecimal total = demand.getUnitPrice() == null ? BigDecimal.ZERO
                : demand.getUnitPrice().multiply(BigDecimal.valueOf(Math.max(days, 0)));

        return DemandVO.Item.builder()
                .id(demand.getId())
                .demandNo(demand.getDemandNo())
                .ownerId(demand.getOwnerId())
                .ownerName(owner == null ? "未知用户" : nameOf(owner))
                .ownerAvatar(owner == null ? null : owner.getAvatar())
                .petId(demand.getPetId())
                .petName(pet == null ? "宠物" : pet.getName())
                .petSpecies(pet == null ? null : pet.getSpecies())
                .petBreed(pet == null ? null : pet.getBreed())
                .petAvatar(pet == null ? null : pet.getAvatar())
                .petAge(pet == null ? null : ageOf(pet.getBirthday()))
                .mode(demand.getMode())
                .startDate(demand.getStartDate())
                .endDate(demand.getEndDate())
                .days(days)
                .unitPrice(demand.getUnitPrice())
                .totalAmount(total)
                .requirements(demand.getRequirements())
                .contactPhone(mine ? demand.getContactPhone() : null)
                .status(demand.getStatus())
                .expireAt(demand.getExpireAt())
                .createdAt(demand.getCreatedAt())
                .applicationCount(applicationRepository.countByDemandId(demand.getId()))
                .applied(applied)
                .myApplicationStatus(myStatus)
                .mine(mine)
                .build();
    }

    public ApplicationVO.Item applicationItem(Application application) {
        User sitter = userRepository.findById(application.getSitterId()).orElse(null);
        SitterProfile profile = sitterProfileRepository.findByUserId(application.getSitterId()).orElse(null);
        List<Review> reviews = reviewRepository.findByToUserIdOrderByIdDesc(application.getSitterId());
        double avg = reviews.stream().mapToInt(Review::getScore).average().orElse(0);
        Demand demand = demandRepository.findById(application.getDemandId()).orElse(null);
        Pet pet = demand == null ? null : petRepository.findById(demand.getPetId()).orElse(null);

        return ApplicationVO.Item.builder()
                .id(application.getId())
                .demandId(application.getDemandId())
                .demandNo(demand == null ? null : demand.getDemandNo())
                .mode(demand == null ? null : demand.getMode())
                .demandStatus(demand == null ? null : demand.getStatus())
                .petName(pet == null ? null : pet.getName())
                .petSpecies(pet == null ? null : pet.getSpecies())
                .petAvatar(pet == null ? null : pet.getAvatar())
                .startDate(demand == null ? null : demand.getStartDate())
                .endDate(demand == null ? null : demand.getEndDate())
                .unitPrice(demand == null ? null : demand.getUnitPrice())
                .sitterId(application.getSitterId())
                .sitterName(sitter == null ? "未知用户" : nameOf(sitter))
                .sitterAvatar(sitter == null ? null : sitter.getAvatar())
                .message(application.getMessage())
                .status(application.getStatus())
                .createdAt(application.getCreatedAt())
                .livingType(profile == null ? null : profile.getLivingType())
                .acceptPetTypes(profile == null ? null : profile.getAcceptPetTypes())
                .experienceYears(profile == null ? null : profile.getExperienceYears())
                .creditScore(profile == null ? null : profile.getCreditScore())
                .totalOrders(profile == null ? null : profile.getTotalOrders())
                .verifyStatus(profile == null ? null : profile.getVerifyStatus())
                .intro(profile == null ? null : profile.getIntro())
                .reviewCount(reviews.size())
                .avgScore(Math.round(avg * 10) / 10.0)
                .build();
    }

    public OrderVO.Item orderItem(BoardingOrder order) {
        User owner = userRepository.findById(order.getOwnerId()).orElse(null);
        User sitter = userRepository.findById(order.getSitterId()).orElse(null);
        Pet pet = petRepository.findById(order.getPetId()).orElse(null);

        return OrderVO.Item.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .demandId(order.getDemandId())
                .ownerId(order.getOwnerId())
                .ownerName(owner == null ? "未知用户" : nameOf(owner))
                .ownerAvatar(owner == null ? null : owner.getAvatar())
                .sitterId(order.getSitterId())
                .sitterName(sitter == null ? "未知用户" : nameOf(sitter))
                .sitterAvatar(sitter == null ? null : sitter.getAvatar())
                .petId(order.getPetId())
                .petName(pet == null ? "宠物" : pet.getName())
                .petSpecies(pet == null ? null : pet.getSpecies())
                .petAvatar(pet == null ? null : pet.getAvatar())
                .mode(order.getMode())
                .startDate(order.getStartDate())
                .endDate(order.getEndDate())
                .days(order.getDays())
                .actualDays(order.getActualDays())
                .unitPrice(order.getUnitPrice())
                .extraFee(order.getExtraFee())
                .serviceFee(order.getServiceFee())
                .amount(order.getAmount())
                .status(order.getStatus())
                .payTime(order.getPayTime())
                .startTime(order.getStartTime())
                .finishTime(order.getFinishTime())
                .sendTime(order.getSendTime())
                .receiveTime(order.getReceiveTime())
                .sendImages(order.getSendImages())
                .receiveImages(order.getReceiveImages())
                .handoverNote(order.getHandoverNote())
                .remark(order.getRemark())
                .createdAt(order.getCreatedAt())
                .logCount(dailyLogRepository.countByOrderId(order.getId()))
                .reviewed(reviewRepository.findByOrderIdAndFromUserId(order.getId(), order.getOwnerId()).isPresent()
                        && reviewRepository.findByOrderIdAndFromUserId(order.getId(), order.getSitterId()).isPresent())
                .build();
    }

    public OrderVO.LogItem logItem(DailyLog log) {
        return OrderVO.LogItem.builder()
                .id(log.getId())
                .logDate(log.getLogDate())
                .feed(log.getFeed())
                .water(log.getWater())
                .walk(log.getWalk())
                .medicine(log.getMedicine())
                .medicineNote(log.getMedicineNote())
                .mood(log.getMood())
                .weight(log.getWeight())
                .images(log.getImages())
                .content(log.getContent())
                .makeup(log.getMakeup())
                .createdAt(log.getCreatedAt())
                .build();
    }

    public OrderVO.AbnormalItem abnormalItem(AbnormalReport report) {
        return OrderVO.AbnormalItem.builder()
                .id(report.getId())
                .type(report.getType())
                .description(report.getDescription())
                .images(report.getImages())
                .status(report.getStatus())
                .handleAction(report.getHandleAction())
                .handleRemark(report.getHandleRemark())
                .handledAt(report.getHandledAt())
                .createdAt(report.getCreatedAt())
                .build();
    }

    public ReviewVO.Item reviewItem(Review review) {
        return ReviewVO.Item.builder()
                .id(review.getId())
                .orderId(review.getOrderId())
                .fromUserId(review.getFromUserId())
                .fromUserName(displayName(review.getFromUserId()))
                .toUserId(review.getToUserId())
                .toUserName(displayName(review.getToUserId()))
                .score(review.getScore())
                .tags(review.getTags())
                .content(review.getContent())
                .createdAt(review.getCreatedAt())
                .build();
    }

    public OrderVO.SitterInfo sitterInfo(SitterProfile profile) {
        if (profile == null) {
            return null;
        }
        return OrderVO.SitterInfo.builder()
                .livingType(profile.getLivingType())
                .acceptPetTypes(profile.getAcceptPetTypes())
                .experienceYears(profile.getExperienceYears())
                .creditScore(profile.getCreditScore())
                .totalOrders(profile.getTotalOrders())
                .verifyStatus(profile.getVerifyStatus())
                .intro(profile.getIntro())
                .build();
    }

    private String nameOf(User user) {
        return user.getNickname() == null || user.getNickname().isBlank()
                ? user.getUsername() : user.getNickname();
    }

    private Integer ageOf(LocalDate birthday) {
        if (birthday == null) {
            return null;
        }
        return Math.max(0, Period.between(birthday, LocalDate.now()).getYears());
    }
}
