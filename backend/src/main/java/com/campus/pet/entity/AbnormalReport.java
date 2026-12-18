package com.campus.pet.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "abnormal_report")
public class AbnormalReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId;

    @Column(nullable = false)
    private Long sitterId;

    /** NOT_EATING / VOMITING / LOST / INJURED / OTHER */
    @Column(nullable = false, length = 24)
    private String type;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(length = 1000)
    private String images;

    /** PENDING / HANDLED / ESCALATED */
    @Column(nullable = false, length = 16)
    private String status = "PENDING";

    private Long handlerId;

    private LocalDateTime handledAt;

    /** CONTINUE / EARLY_END */
    @Column(length = 16)
    private String handleAction;

    @Column(length = 300)
    private String handleRemark;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
