package com.campus.pet.service;

import com.campus.pet.common.Status;
import com.campus.pet.entity.BoardingOrder;
import com.campus.pet.repository.BoardingOrderRepository;
import com.campus.pet.repository.DailyLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 定时任务：
 * 1) 每天 00:10 把到达开始日的已托管订单推进为服务中；
 * 2) 每天 21:00 扫描服务中但当天未打卡的订单并提醒（日志输出）；
 * 3) 每小时把超过 24 小时未处理的异常升级为管理员仲裁。
 */
@Component
public class ScheduledJobs {

    private static final Logger log = LoggerFactory.getLogger(ScheduledJobs.class);

    private final BoardingOrderRepository orderRepository;
    private final DailyLogRepository dailyLogRepository;
    private final AdminService adminService;

    public ScheduledJobs(BoardingOrderRepository orderRepository,
                         DailyLogRepository dailyLogRepository,
                         AdminService adminService) {
        this.orderRepository = orderRepository;
        this.dailyLogRepository = dailyLogRepository;
        this.adminService = adminService;
    }

    @Scheduled(cron = "0 10 0 * * *")
    @Transactional
    public void autoStartOrders() {
        List<BoardingOrder> paid = orderRepository.findByStatus(Status.ORDER_PAID);
        for (BoardingOrder order : paid) {
            if (!LocalDate.now().isBefore(order.getStartDate())) {
                order.setStatus(Status.ORDER_BOARDING);
                order.setStartTime(LocalDateTime.now());
                orderRepository.save(order);
                log.info("定时任务：订单 {} 自动进入服务中", order.getOrderNo());
            }
        }
    }

    @Scheduled(cron = "0 0 21 * * *")
    public void remindMissingLogs() {
        LocalDate today = LocalDate.now();
        for (BoardingOrder order : orderRepository.findByStatus(Status.ORDER_BOARDING)) {
            if (!today.isBefore(order.getStartDate()) && !today.isAfter(order.getEndDate())
                    && !dailyLogRepository.existsByOrderIdAndLogDate(order.getId(), today)) {
                log.warn("打卡提醒：订单 {}（{}）今日尚未打卡", order.getOrderNo(), order.getPetId());
            }
        }
    }

    @Scheduled(cron = "0 0 * * * *")
    public void escalateAbnormalReports() {
        int count = adminService.escalateTimeoutAbnormals();
        if (count > 0) {
            log.warn("定时任务：{} 条异常上报超过 24 小时未处理，已升级管理员仲裁", count);
        }
    }
}
