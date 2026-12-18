package com.campus.pet.service;

import com.campus.pet.common.BizException;
import com.campus.pet.common.Codes;
import com.campus.pet.common.PageResult;
import com.campus.pet.common.Status;
import com.campus.pet.common.UserContext;
import com.campus.pet.dto.OrderReq;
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
import com.campus.pet.repository.AbnormalReportRepository;
import com.campus.pet.repository.BoardingOrderRepository;
import com.campus.pet.repository.DailyLogRepository;
import com.campus.pet.repository.PetRepository;
import com.campus.pet.repository.ReviewRepository;
import com.campus.pet.repository.SitterProfileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private final BoardingOrderRepository orderRepository;
    private final PetRepository petRepository;
    private final DailyLogRepository dailyLogRepository;
    private final AbnormalReportRepository abnormalReportRepository;
    private final ReviewRepository reviewRepository;
    private final SitterProfileRepository sitterProfileRepository;
    private final WalletService walletService;
    private final ViewAssembler assembler;
    private final BigDecimal feeRate;

    public OrderService(BoardingOrderRepository orderRepository,
                        PetRepository petRepository,
                        DailyLogRepository dailyLogRepository,
                        AbnormalReportRepository abnormalReportRepository,
                        ReviewRepository reviewRepository,
                        SitterProfileRepository sitterProfileRepository,
                        WalletService walletService,
                        ViewAssembler assembler,
                        @Value("${app.service-fee-rate:0.08}") BigDecimal feeRate) {
        this.orderRepository = orderRepository;
        this.petRepository = petRepository;
        this.dailyLogRepository = dailyLogRepository;
        this.abnormalReportRepository = abnormalReportRepository;
        this.reviewRepository = reviewRepository;
        this.sitterProfileRepository = sitterProfileRepository;
        this.walletService = walletService;
        this.assembler = assembler;
        this.feeRate = feeRate;
    }

    /**
     * 选定寄养人后生成订单。uk(demand_id) 兜底：一个需求只能生成一张订单。
     */
    @Transactional
    public BoardingOrder createByApplication(Application application, Demand demand) {
        if (orderRepository.findByDemandId(demand.getId()).isPresent()) {
            throw new BizException(409, "该需求已生成订单，不能重复创建");
        }
        Pet pet = petRepository.findById(demand.getPetId())
                .orElseThrow(() -> new BizException(404, "宠物档案不存在"));
        int days = (int) (ChronoUnit.DAYS.between(demand.getStartDate(), demand.getEndDate()) + 1);

        BoardingOrder order = new BoardingOrder();
        order.setOrderNo(Codes.orderNo());
        order.setDemandId(demand.getId());
        order.setOwnerId(demand.getOwnerId());
        order.setSitterId(application.getSitterId());
        order.setPetId(pet.getId());
        order.setMode(demand.getMode());
        order.setStartDate(demand.getStartDate());
        order.setEndDate(demand.getEndDate());
        order.setDays(days);
        order.setUnitPrice(demand.getUnitPrice());
        order.setExtraFee(BigDecimal.ZERO);
        order.setAmount(demand.getUnitPrice().multiply(BigDecimal.valueOf(days)));
        order.setStatus(Status.ORDER_PENDING_PAY);
        try {
            return orderRepository.saveAndFlush(order);
        } catch (DataIntegrityViolationException e) {
            throw new BizException(409, "该需求已生成订单，不能重复创建");
        }
    }

    public PageResult<OrderVO.Item> mine(String status, int page, int size) {
        Long userId = UserContext.requireUserId();
        int sizeValue = Math.min(Math.max(size, 1), 50);
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), sizeValue);
        Page<BoardingOrder> result;
        if (Status.ROLE_SITTER.equals(UserContext.role())) {
            result = (status == null || status.isBlank())
                    ? orderRepository.findBySitterIdOrderByIdDesc(userId, pageable)
                    : orderRepository.findBySitterIdAndStatusOrderByIdDesc(userId, status, pageable);
        } else {
            result = (status == null || status.isBlank())
                    ? orderRepository.findByOwnerIdOrderByIdDesc(userId, pageable)
                    : orderRepository.findByOwnerIdAndStatusOrderByIdDesc(userId, status, pageable);
        }
        List<OrderVO.Item> list = result.getContent().stream().map(assembler::orderItem).toList();
        return PageResult.of(result.getTotalElements(), list, page, sizeValue);
    }

    public OrderVO.Detail detail(Long orderId) {
        Long userId = UserContext.requireUserId();
        BoardingOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BizException(404, "订单不存在"));
        boolean admin = Status.ROLE_ADMIN.equals(UserContext.role());
        if (!admin && !order.getOwnerId().equals(userId) && !order.getSitterId().equals(userId)) {
            throw new BizException(403, "无权查看该订单");
        }
        return assembleDetail(order, userId, admin);
    }

    @Transactional
    public OrderVO.Item pay(Long orderId) {
        Long userId = UserContext.requireUserId();
        BoardingOrder order = lock(orderId);
        if (!order.getOwnerId().equals(userId)) {
            throw new BizException(403, "只有需求发起人可以支付");
        }
        if (!Status.ORDER_PENDING_PAY.equals(order.getStatus())) {
            throw new BizException(409, "当前订单状态不允许支付");
        }
        walletService.freeze(userId, order.getAmount(), order.getId(), "托管冻结：" + order.getOrderNo());
        order.setStatus(Status.ORDER_PAID);
        order.setPayTime(LocalDateTime.now());
        orderRepository.save(order);
        return assembler.orderItem(order);
    }

    /**
     * 到达服务开始日后由主人手动开始；定时任务也会在当天自动推进。
     */
    @Transactional
    public OrderVO.Item start(Long orderId) {
        Long userId = UserContext.requireUserId();
        BoardingOrder order = lock(orderId);
        if (!order.getOwnerId().equals(userId) && !Status.ROLE_ADMIN.equals(UserContext.role())) {
            throw new BizException(403, "只有需求发起人可以开始服务");
        }
        if (!Status.ORDER_PAID.equals(order.getStatus())) {
            throw new BizException(409, "只有已托管付款的订单可以开始服务");
        }
        if (LocalDate.now().isBefore(order.getStartDate())) {
            throw new BizException(400, "未到服务开始日期，暂不能开始");
        }
        order.setStatus(Status.ORDER_BOARDING);
        order.setStartTime(LocalDateTime.now());
        orderRepository.save(order);
        return assembler.orderItem(order);
    }

    /**
     * 每日打卡：uk(order_id, log_date) 保证一天一条；重复提交走补卡，每单限一次。
     */
    @Transactional
    public OrderVO.LogItem addLog(Long orderId, OrderReq.Log req) {
        Long userId = UserContext.requireUserId();
        BoardingOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BizException(404, "订单不存在"));
        if (!order.getSitterId().equals(userId)) {
            throw new BizException(403, "只有本单寄养人可以提交打卡");
        }
        if (!Status.ORDER_BOARDING.equals(order.getStatus())) {
            throw new BizException(409, "当前订单不在服务中，不能打卡");
        }
        LocalDate date = req.logDate() == null ? LocalDate.now() : req.logDate();
        LocalDate lastAllowed = order.getEndDate().isBefore(LocalDate.now()) ? order.getEndDate() : LocalDate.now();
        if (date.isBefore(order.getStartDate()) || date.isAfter(lastAllowed)) {
            throw new BizException(400, "只能补录服务期内且不晚于今天的打卡");
        }

        DailyLog existing = dailyLogRepository.findByOrderIdAndLogDate(orderId, date).orElse(null);
        if (existing != null) {
            if (Boolean.TRUE.equals(existing.getMakeup())) {
                throw new BizException(409, "该日期已补卡过，不能再次修改");
            }
            if (dailyLogRepository.countByOrderIdAndMakeupTrue(orderId) >= 1) {
                throw new BizException(409, "每单只能补卡 1 次，补卡机会已用完");
            }
            fillLog(existing, req, date);
            existing.setMakeup(true);
            return assembler.logItem(dailyLogRepository.save(existing));
        }

        DailyLog log = new DailyLog();
        log.setOrderId(orderId);
        fillLog(log, req, date);
        try {
            return assembler.logItem(dailyLogRepository.saveAndFlush(log));
        } catch (DataIntegrityViolationException e) {
            throw new BizException(409, "当天已有打卡记录，请勿重复提交");
        }
    }

    @Transactional
    public OrderVO.AbnormalItem reportAbnormal(Long orderId, OrderReq.Abnormal req) {
        Long userId = UserContext.requireUserId();
        BoardingOrder order = lock(orderId);
        if (!order.getSitterId().equals(userId)) {
            throw new BizException(403, "只有本单寄养人可以上报异常");
        }
        if (!Status.ORDER_BOARDING.equals(order.getStatus())) {
            throw new BizException(409, "只有服务中的订单可以上报异常");
        }
        AbnormalReport report = new AbnormalReport();
        report.setOrderId(orderId);
        report.setSitterId(userId);
        report.setType(req.type());
        report.setDescription(req.description());
        report.setImages(req.images());
        report.setStatus("PENDING");
        abnormalReportRepository.save(report);

        order.setStatus(Status.ORDER_ABNORMAL);
        orderRepository.save(order);
        return assembler.abnormalItem(report);
    }

    /**
     * 主人处置异常：继续服务，或提前结束进入交接结算。
     */
    @Transactional
    public OrderVO.Detail handleAbnormal(Long orderId, OrderReq.Handle req) {
        Long userId = UserContext.requireUserId();
        BoardingOrder order = lock(orderId);
        if (!order.getOwnerId().equals(userId) && !Status.ROLE_ADMIN.equals(UserContext.role())) {
            throw new BizException(403, "只有需求发起人可以处置异常");
        }
        AbnormalReport report = currentReport(orderId);
        applyHandle(order, report, req.action(), req.remark(), userId);
        return assembleDetail(order, userId, Status.ROLE_ADMIN.equals(UserContext.role()));
    }

    @Transactional
    public OrderVO.Detail arbitrate(Long orderId, String action, String remark) {
        Long adminId = UserContext.requireUserId();
        BoardingOrder order = lock(orderId);
        AbnormalReport report = currentReport(orderId);
        applyHandle(order, report, action, remark, adminId);
        return assembleDetail(order, adminId, true);
    }

    /**
     * 交接：寄养人送回（SEND）-> 主人接宠确认（RECEIVE），双方都要留现状照片。
     */
    @Transactional
    public OrderVO.Item handover(Long orderId, OrderReq.Handover req) {
        Long userId = UserContext.requireUserId();
        BoardingOrder order = lock(orderId);
        if (!Status.ORDER_BOARDING.equals(order.getStatus())) {
            throw new BizException(409, "只有服务中的订单可以交接");
        }
        if (req.images() == null || req.images().isBlank()) {
            throw new BizException(400, "交接必须上传宠物现状照片");
        }
        if ("SEND".equals(req.stage())) {
            if (!order.getSitterId().equals(userId)) {
                throw new BizException(403, "只有本单寄养人可以确认送宠");
            }
            if (order.getSendTime() != null) {
                throw new BizException(409, "送宠交接已确认，请等待主人接宠");
            }
            order.setSendTime(LocalDateTime.now());
            order.setSendImages(req.images());
            order.setHandoverNote(req.note());
        } else {
            if (!order.getOwnerId().equals(userId)) {
                throw new BizException(403, "只有需求发起人可以确认接宠");
            }
            if (order.getSendTime() == null) {
                throw new BizException(409, "寄养人还未确认送宠");
            }
            if (order.getReceiveTime() != null) {
                throw new BizException(409, "接宠交接已确认");
            }
            order.setReceiveTime(LocalDateTime.now());
            order.setReceiveImages(req.images());
            if (req.note() != null && !req.note().isBlank()) {
                order.setHandoverNote(req.note());
            }
            order.setStatus(Status.ORDER_HANDOVER);
        }
        orderRepository.save(order);
        return assembler.orderItem(order);
    }

    /**
     * 结算：解冻托管 -> 退差额 -> 寄养人入账 -> 平台抽成 -> 改状态，全部在一个事务内。
     */
    @Transactional
    public OrderVO.Detail finish(Long orderId) {
        Long userId = UserContext.requireUserId();
        BoardingOrder order = lock(orderId);
        if (!order.getOwnerId().equals(userId)) {
            throw new BizException(403, "只有需求发起人可以确认完成");
        }
        if (!Status.ORDER_HANDOVER.equals(order.getStatus())) {
            throw new BizException(409, "订单还未完成交接，不能结算");
        }
        if (order.getSendTime() == null || order.getReceiveTime() == null) {
            throw new BizException(409, "送宠与接宠双方确认尚未完成");
        }

        int actualDays = order.getActualDays() != null ? order.getActualDays() : servedDays(order);
        BigDecimal pay = order.getUnitPrice().multiply(BigDecimal.valueOf(actualDays)).add(order.getExtraFee());
        BigDecimal fee = pay.multiply(feeRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal refund = order.getAmount().subtract(pay);

        walletService.releaseFrozen(order.getOwnerId(), order.getAmount(), orderId, "托管解冻：" + order.getOrderNo());
        if (refund.compareTo(BigDecimal.ZERO) > 0) {
            walletService.refund(order.getOwnerId(), refund, orderId, "提前结束退回差额");
        } else if (refund.compareTo(BigDecimal.ZERO) < 0) {
            walletService.charge(order.getOwnerId(), refund.negate(), orderId, "结算补收加项费用");
        }
        walletService.income(order.getSitterId(), pay, orderId, "寄养服务收入");
        walletService.serviceFee(order.getSitterId(), fee, orderId, "平台服务费 " + feeRate.multiply(BigDecimal.valueOf(100)).stripTrailingZeros() + "%");

        order.setActualDays(actualDays);
        order.setServiceFee(fee);
        order.setFinishTime(LocalDateTime.now());
        order.setStatus(actualDays < order.getDays() ? Status.ORDER_EARLY_ENDED : Status.ORDER_COMPLETED);
        orderRepository.save(order);

        sitterProfileRepository.findByUserId(order.getSitterId()).ifPresent(profile -> {
            profile.setTotalOrders(profile.getTotalOrders() + 1);
            profile.setCreditScore(Math.min(100, profile.getCreditScore() + 2));
            sitterProfileRepository.save(profile);
        });

        return assembleDetail(order, userId, false);
    }

    @Transactional
    public ReviewVO.Item review(Long orderId, OrderReq.Review req) {
        Long userId = UserContext.requireUserId();
        BoardingOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BizException(404, "订单不存在"));
        boolean owner = order.getOwnerId().equals(userId);
        boolean sitter = order.getSitterId().equals(userId);
        if (!owner && !sitter) {
            throw new BizException(403, "只有订单双方可以评价");
        }
        if (!Status.ORDER_COMPLETED.equals(order.getStatus())
                && !Status.ORDER_EARLY_ENDED.equals(order.getStatus())) {
            throw new BizException(409, "订单结算完成后才能评价");
        }
        if (reviewRepository.findByOrderIdAndFromUserId(orderId, userId).isPresent()) {
            throw new BizException(409, "你已经评价过该订单");
        }
        Review review = new Review();
        review.setOrderId(orderId);
        review.setFromUserId(userId);
        review.setToUserId(owner ? order.getSitterId() : order.getOwnerId());
        review.setScore(req.score());
        review.setTags(req.tags());
        review.setContent(req.content());
        reviewRepository.save(review);

        if (owner) {
            sitterProfileRepository.findByUserId(order.getSitterId()).ifPresent(profile -> {
                int delta = req.score() >= 4 ? 1 : (req.score() <= 2 ? -3 : 0);
                profile.setCreditScore(Math.max(0, Math.min(100, profile.getCreditScore() + delta)));
                sitterProfileRepository.save(profile);
            });
        }
        return assembler.reviewItem(review);
    }

    public List<OrderVO.Item> listForAdmin() {
        return orderRepository.findAllByOrderByIdDesc().stream()
                .map(assembler::orderItem).toList();
    }

    private void applyHandle(BoardingOrder order, AbnormalReport report, String action, String remark, Long handlerId) {
        if (!Status.ORDER_ABNORMAL.equals(order.getStatus())) {
            throw new BizException(409, "订单当前不处于异常挂起状态");
        }
        report.setStatus("HANDLED");
        report.setHandlerId(handlerId);
        report.setHandledAt(LocalDateTime.now());
        report.setHandleAction(action);
        report.setHandleRemark(remark);
        abnormalReportRepository.save(report);

        if ("EARLY_END".equals(action)) {
            int served = (int) (ChronoUnit.DAYS.between(order.getStartDate(), LocalDate.now()) + 1);
            served = Math.max(1, Math.min(served, order.getDays()));
            order.setActualDays(served);
            if (LocalDate.now().isBefore(order.getEndDate())) {
                order.setEndDate(LocalDate.now());
            }
            order.setStatus(Status.ORDER_HANDOVER);
            order.setRemark("异常提前结束：" + (remark == null ? "" : remark));
        } else {
            order.setStatus(Status.ORDER_BOARDING);
            order.setRemark("异常处置后继续服务：" + (remark == null ? "" : remark));
        }
        orderRepository.save(order);
    }

    private AbnormalReport currentReport(Long orderId) {
        return abnormalReportRepository.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(orderId, "PENDING")
                .orElseGet(() -> abnormalReportRepository.findByOrderIdOrderByCreatedAtDesc(orderId).stream()
                        .filter(r -> !"HANDLED".equals(r.getStatus()))
                        .findFirst()
                        .orElseThrow(() -> new BizException(404, "没有待处理的异常上报")));
    }

    /**
     * 实际服务天数：不足一天按一天计，且不超过计划天数。
     */
    private int servedDays(BoardingOrder order) {
        LocalDate end = order.getEndDate().isBefore(LocalDate.now()) ? order.getEndDate() : LocalDate.now();
        long served = ChronoUnit.DAYS.between(order.getStartDate(), end) + 1;
        return (int) Math.max(1, Math.min(served, order.getDays()));
    }

    private void fillLog(DailyLog log, OrderReq.Log req, LocalDate date) {        log.setLogDate(date);
        log.setFeed(Boolean.TRUE.equals(req.feed()));
        log.setWater(Boolean.TRUE.equals(req.water()));
        log.setWalk(Boolean.TRUE.equals(req.walk()));
        log.setMedicine(Boolean.TRUE.equals(req.medicine()));
        log.setMedicineNote(req.medicineNote());
        log.setMood(req.mood() == null || req.mood().isBlank() ? "NORMAL" : req.mood());
        log.setWeight(req.weight());
        log.setImages(req.images());
        log.setContent(req.content());
    }

    private BoardingOrder lock(Long orderId) {
        return orderRepository.findForUpdate(orderId)
                .orElseThrow(() -> new BizException(404, "订单不存在"));
    }

    private OrderVO.Detail assembleDetail(BoardingOrder order, Long userId, boolean admin) {
        boolean owner = order.getOwnerId().equals(userId);
        boolean sitter = order.getSitterId().equals(userId);
        Pet pet = petRepository.findById(order.getPetId()).orElse(null);
        SitterProfile profile = sitterProfileRepository.findByUserId(order.getSitterId()).orElse(null);

        List<OrderVO.LogItem> logs = dailyLogRepository.findByOrderIdOrderByLogDateAsc(order.getId())
                .stream().map(assembler::logItem).toList();
        List<OrderVO.AbnormalItem> abnormals = abnormalReportRepository.findByOrderIdOrderByCreatedAtDesc(order.getId())
                .stream().map(assembler::abnormalItem).toList();
        List<ReviewVO.Item> reviews = reviewRepository.findByOrderIdOrderByIdAsc(order.getId())
                .stream().map(assembler::reviewItem).toList();

        boolean completed = Status.ORDER_COMPLETED.equals(order.getStatus())
                || Status.ORDER_EARLY_ENDED.equals(order.getStatus());
        boolean ownerReviewed = reviewRepository.findByOrderIdAndFromUserId(order.getId(), order.getOwnerId()).isPresent();
        boolean sitterReviewed = reviewRepository.findByOrderIdAndFromUserId(order.getId(), order.getSitterId()).isPresent();

        Map<String, Boolean> actions = new LinkedHashMap<>();
        actions.put("canPay", owner && Status.ORDER_PENDING_PAY.equals(order.getStatus()));
        actions.put("canStart", (owner || admin) && Status.ORDER_PAID.equals(order.getStatus())
                && !LocalDate.now().isBefore(order.getStartDate()));
        actions.put("canLog", sitter && Status.ORDER_BOARDING.equals(order.getStatus()));
        actions.put("canAbnormal", sitter && Status.ORDER_BOARDING.equals(order.getStatus()));
        actions.put("canSend", sitter && Status.ORDER_BOARDING.equals(order.getStatus()) && order.getSendTime() == null);
        actions.put("canReceive", owner && Status.ORDER_BOARDING.equals(order.getStatus()) && order.getSendTime() != null);
        actions.put("canHandleAbnormal", (owner || admin) && Status.ORDER_ABNORMAL.equals(order.getStatus()));
        actions.put("canFinish", owner && Status.ORDER_HANDOVER.equals(order.getStatus()));
        actions.put("canReview", completed && (owner ? !ownerReviewed : sitter && !sitterReviewed));

        return OrderVO.Detail.builder()
                .order(assembler.orderItem(order))
                .pet(assembler.petInfo(pet))
                .owner(assembler.userInfo(order.getOwnerId()))
                .sitter(assembler.userInfo(order.getSitterId()))
                .sitterInfo(assembler.sitterInfo(profile))
                .logs(logs)
                .abnormals(abnormals)
                .reviews(reviews)
                .timeline(buildTimeline(order, logs, abnormals, reviews))
                .actions(actions)
                .build();
    }

    private List<OrderVO.TimelineItem> buildTimeline(BoardingOrder order, List<OrderVO.LogItem> logs,
                                                     List<OrderVO.AbnormalItem> abnormals,
                                                     List<ReviewVO.Item> reviews) {
        List<OrderVO.TimelineItem> items = new ArrayList<>();
        add(items, order.getCreatedAt(), "提交订单", "等待主人托管付款", "created");
        add(items, order.getPayTime(), "托管付款", "托管金额 ¥" + order.getAmount(), "pay");
        add(items, order.getStartTime(), "开始服务", "订单进入服务中，寄养人开始每日打卡", "start");
        for (OrderVO.LogItem log : logs) {
            StringBuilder desc = new StringBuilder();
            if (Boolean.TRUE.equals(log.getFeed())) desc.append("喂食 ");
            if (Boolean.TRUE.equals(log.getWater())) desc.append("换水 ");
            if (Boolean.TRUE.equals(log.getWalk())) desc.append("遛狗 ");
            if (Boolean.TRUE.equals(log.getMedicine())) desc.append("用药 ");
            if (log.getContent() != null) desc.append(log.getContent());
            if (Boolean.TRUE.equals(log.getMakeup())) desc.append("（补卡）");
            add(items, log.getCreatedAt(), "每日打卡 · " + log.getLogDate(), desc.toString().trim(), "log");
        }
        for (OrderVO.AbnormalItem report : abnormals) {
            add(items, report.getCreatedAt(), "异常上报", report.getDescription(), "abnormal");
            if (report.getHandledAt() != null) {
                add(items, report.getHandledAt(), "异常处置",
                        "EARLY_END".equals(report.getHandleAction()) ? "提前结束并进入结算" : "继续服务",
                        "handle");
            }
        }
        add(items, order.getSendTime(), "寄养人送宠交接", "已上传宠物现状照片", "handover");
        add(items, order.getReceiveTime(), "主人接宠确认", "交接完成，等待结算", "handover");
        add(items, order.getFinishTime(), "结算完成",
                "托管金额 ¥" + order.getAmount() + "，平台服务费 ¥" + order.getServiceFee(), "finish");
        for (ReviewVO.Item review : reviews) {
            add(items, review.getCreatedAt(), "双方评价", review.getFromUserName() + " 给出 " + review.getScore() + " 星", "review");
        }
        items.sort(Comparator.comparing(OrderVO.TimelineItem::getTime,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return items;
    }

    private void add(List<OrderVO.TimelineItem> items, LocalDateTime time, String title, String desc, String type) {
        if (time == null) {
            return;
        }
        items.add(OrderVO.TimelineItem.builder()
                .time(time).title(title).description(desc).type(type).build());
    }
}

