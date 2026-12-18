package com.campus.pet.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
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
@Table(name = "daily_log",
        uniqueConstraints = @UniqueConstraint(name = "uk_order_log_date", columnNames = {"order_id", "log_date"}))
public class DailyLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    private Boolean feed = Boolean.FALSE;

    private Boolean water = Boolean.FALSE;

    private Boolean walk = Boolean.FALSE;

    private Boolean medicine = Boolean.FALSE;

    @Column(length = 100)
    private String medicineNote;

    /** GOOD / NORMAL / LOW */
    @Column(length = 16)
    private String mood;

    @Column(precision = 5, scale = 2)
    private BigDecimal weight;

    @Column(length = 1000)
    private String images;

    @Column(length = 300)
    private String content;

    @Column(name = "is_makeup", nullable = false)
    private Boolean makeup = Boolean.FALSE;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
