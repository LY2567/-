package com.campus.pet.service;

import com.campus.pet.common.BizException;
import com.campus.pet.dto.AdminVO;
import com.campus.pet.dto.StatsVO;
import com.campus.pet.entity.AbnormalReport;
import com.campus.pet.entity.BoardingOrder;
import com.campus.pet.entity.Pet;
import com.campus.pet.entity.SitterProfile;
import com.campus.pet.entity.User;
import com.campus.pet.repository.AbnormalReportRepository;
import com.campus.pet.repository.BoardingOrderRepository;
import com.campus.pet.repository.DailyLogRepository;
import com.campus.pet.repository.PetRepository;
import com.campus.pet.repository.SitterProfileRepository;
import com.campus.pet.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private static final Map<String, String> SPECIES_NAMES = Map.of("CAT", "猫咪", "DOG", "狗狗", "OTHER", "其他");
    private static final Map<String, String> STATUS_NAMES = new LinkedHashMap<>();

    static {
        STATUS_NAMES.put("PENDING_PAY", "待付款");
        STATUS_NAMES.put("PAID", "已托管");
        STATUS_NAMES.put("BOARDING", "服务中");
        STATUS_NAMES.put("ABNORMAL", "异常挂起");
        STATUS_NAMES.put("HANDOVER", "待交接");
        STATUS_NAMES.put("COMPLETED", "已完成");
        STATUS_NAMES.put("EARLY_ENDED", "提前结束");
    }

    private final BoardingOrderRepository orderRepository;
    private final AbnormalReportRepository abnormalReportRepository;
    private final DailyLogRepository dailyLogRepository;
    private final SitterProfileRepository sitterProfileRepository;
    private final PetRepository petRepository;
    private final UserRepository userRepository;
    private final OrderService orderService;

    public AdminService(BoardingOrderRepository orderRepository,
                        AbnormalReportRepository abnormalReportRepository,
                        DailyLogRepository dailyLogRepository,
                        SitterProfileRepository sitterProfileRepository,
                        PetRepository petRepository,
                        UserRepository userRepository,
                        OrderService orderService) {
        this.orderRepository = orderRepository;
        this.abnormalReportRepository = abnormalReportRepository;
        this.dailyLogRepository = dailyLogRepository;
        this.sitterProfileRepository = sitterProfileRepository;
        this.petRepository = petRepository;
        this.userRepository = userRepository;
        this.orderService = orderService;
    }

    public StatsVO.Overview overview() {
        List<BoardingOrder> orders = orderRepository.findAll();
        long completed = orders.stream()
                .filter(o -> List.of("COMPLETED", "EARLY_ENDED").contains(o.getStatus())).count();
        long boarding = orders.stream()
                .filter(o -> List.of("BOARDING", "ABNORMAL").contains(o.getStatus())).count();

        Map<String, Long> species = new LinkedHashMap<>();
        Map<String, Long> statusCount = new LinkedHashMap<>();
        STATUS_NAMES.keySet().forEach(key -> statusCount.put(key, 0L));
        for (BoardingOrder order : orders) {
            Pet pet = petRepository.findById(order.getPetId()).orElse(null);
            String name = pet == null ? "其他" : SPECIES_NAMES.getOrDefault(pet.getSpecies(), "其他");
            species.merge(name, 1L, Long::sum);
            statusCount.merge(order.getStatus(), 1L, Long::sum);
        }

        List<StatsVO.TrendPoint> trend = new ArrayList<>();
        DateTimeFormatter dayFormat = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            long count = orders.stream()
                    .filter(o -> o.getCreatedAt() != null && o.getCreatedAt().toLocalDate().equals(day))
                    .count();
            BigDecimal amount = orders.stream()
                    .filter(o -> o.getCreatedAt() != null && o.getCreatedAt().toLocalDate().equals(day))
                    .map(BoardingOrder::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            trend.add(new StatsVO.TrendPoint(day.format(dayFormat), count, amount));
        }

        long expectedLogs = 0;
        long actualLogs = 0;
        for (BoardingOrder order : orders) {
            if (!List.of("BOARDING", "ABNORMAL", "COMPLETED", "EARLY_ENDED", "HANDOVER").contains(order.getStatus())) {
                continue;
            }
            LocalDate end = order.getEndDate().isBefore(LocalDate.now()) ? order.getEndDate() : LocalDate.now();
            LocalDate start = order.getStartDate();
            long days = Math.max(0, end.toEpochDay() - start.toEpochDay() + 1);
            expectedLogs += days;
            actualLogs += dailyLogRepository.countByOrderId(order.getId());
        }
        double logRate = expectedLogs == 0 ? 0
                : Math.min(100, actualLogs * 100.0 / expectedLogs);

        long abnormalOrders = orders.stream().filter(o -> abnormalReportRepository.countByOrderId(o.getId()) > 0).count();
        double abnormalRate = orders.isEmpty() ? 0 : abnormalOrders * 100.0 / orders.size();

        List<StatsVO.NameValue> speciesValues = new ArrayList<>();
        species.forEach((k, v) -> speciesValues.add(new StatsVO.NameValue(k, v)));
        List<StatsVO.NameValue> statusValues = new ArrayList<>();
        statusCount.forEach((k, v) -> statusValues.add(new StatsVO.NameValue(
                STATUS_NAMES.getOrDefault(k, k), v)));

        return StatsVO.Overview.builder()
                .userCount(userRepository.count())
                .ownerCount(userRepository.countByRole("OWNER"))
                .sitterCount(userRepository.countByRole("SITTER"))
                .orderCount(orders.size())
                .completedCount(completed)
                .boardingCount(boarding)
                .boardingAmount(scale(orderRepository.sumBoardingAmount()))
                .serviceFee(scale(orderRepository.sumServiceFee()))
                .pendingSitters(sitterProfileRepository.countByVerifyStatus("PENDING"))
                .pendingAbnormals(abnormalReportRepository.countByStatus("PENDING")
                        + abnormalReportRepository.countByStatus("ESCALATED"))
                .logOnTimeRate(round1(logRate))
                .abnormalRate(round1(abnormalRate))
                .speciesDistribution(speciesValues)
                .statusDistribution(statusValues)
                .trend(trend)
                .build();
    }

    public List<AdminVO.UserRow> users() {
        List<AdminVO.UserRow> rows = new ArrayList<>();
        for (User user : userRepository.findAll()) {
            SitterProfile profile = sitterProfileRepository.findByUserId(user.getId()).orElse(null);
            rows.add(AdminVO.UserRow.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .nickname(user.getNickname())
                    .phone(user.getPhone())
                    .role(user.getRole())
                    .status(user.getStatus())
                    .createdAt(user.getCreatedAt())
                    .verifyStatus(profile == null ? null : profile.getVerifyStatus())
                    .totalOrders(profile == null ? null : profile.getTotalOrders())
                    .creditScore(profile == null ? null : profile.getCreditScore())
                    .build());
        }
        return rows;
    }

    @Transactional
    public void setUserStatus(Long userId, String status) {
        if (!List.of("ACTIVE", "BANNED").contains(status)) {
            throw new BizException(400, "状态只能是 ACTIVE 或 BANNED");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BizException(404, "用户不存在"));
        if ("ADMIN".equals(user.getRole())) {
            throw new BizException(400, "不能封禁管理员账号");
        }
        user.setStatus(status);
        userRepository.save(user);
    }

    public List<AdminVO.AbnormalCase> abnormalCases() {
        List<AdminVO.AbnormalCase> cases = new ArrayList<>();
        for (String status : List.of("PENDING", "ESCALATED")) {
            for (AbnormalReport report : abnormalReportRepository.findByStatusOrderByCreatedAtAsc(status)) {
                BoardingOrder order = orderRepository.findById(report.getOrderId()).orElse(null);
                if (order == null) {
                    continue;
                }
                Pet pet = petRepository.findById(order.getPetId()).orElse(null);
                cases.add(AdminVO.AbnormalCase.builder()
                        .reportId(report.getId())
                        .orderId(order.getId())
                        .orderNo(order.getOrderNo())
                        .petName(pet == null ? null : pet.getName())
                        .ownerName(userRepository.findById(order.getOwnerId())
                                .map(User::getNickname).orElse(null))
                        .sitterName(userRepository.findById(order.getSitterId())
                                .map(User::getNickname).orElse(null))
                        .type(report.getType())
                        .description(report.getDescription())
                        .images(report.getImages())
                        .status(report.getStatus())
                        .createdAt(report.getCreatedAt())
                        .hoursPending(Duration.between(report.getCreatedAt(), LocalDateTime.now()).toHours())
                        .build());
            }
        }
        return cases;
    }

    public void arbitrate(Long orderId, String action, String remark) {
        orderService.arbitrate(orderId, action, remark);
    }

    /**
     * 异常超过 24 小时未处理，升级为管理员仲裁。
     */
    @Transactional
    public int escalateTimeoutAbnormals() {
        int escalated = 0;
        for (AbnormalReport report : abnormalReportRepository.findByStatusOrderByCreatedAtAsc("PENDING")) {
            if (report.getCreatedAt().plusHours(24).isBefore(LocalDateTime.now())) {
                report.setStatus("ESCALATED");
                abnormalReportRepository.save(report);
                escalated++;
            }
        }
        return escalated;
    }

    private double round1(double value) {
        return BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    private BigDecimal scale(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }
}
