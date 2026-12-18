package com.campus.pet.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "boarding_order",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_order_no", columnNames = "order_no"),
                @UniqueConstraint(name = "uk_demand", columnNames = "demand_id")
        })
public class BoardingOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 32)
    private String orderNo;

    @Column(nullable = false)
    private Long demandId;

    @Column(nullable = false)
    private Long ownerId;

    @Column(nullable = false)
    private Long sitterId;

    @Column(nullable = false)
    private Long petId;

    /** BOARDING / DROP_IN */
    @Column(nullable = false, length = 16)
    private String mode;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private Integer days;

    private Integer actualDays;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal extraFee = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal serviceFee = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    /** PENDING_PAY / PAID / BOARDING / ABNORMAL / HANDOVER / COMPLETED / EARLY_ENDED */
    @Column(nullable = false, length = 24)
    private String status = "PENDING_PAY";

    private LocalDateTime payTime;

    private LocalDateTime startTime;

    private LocalDateTime finishTime;

    /** 送宠交接（寄养人送回）：时间、照片、备注 */
    private LocalDateTime sendTime;

    @Column(length = 500)
    private String sendImages;

    private LocalDateTime receiveTime;

    @Column(length = 500)
    private String receiveImages;

    @Column(length = 300)
    private String handoverNote;

    @Column(length = 300)
    private String remark;

    @Version
    @Column(nullable = false)
    private Integer version;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
