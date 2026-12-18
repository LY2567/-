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
@Table(name = "sitter_profile")
public class SitterProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    /** 居住情况：CAMPUS_DORM / OFF_CAMPUS / WITH_FAMILY */
    @Column(length = 24)
    private String livingType;

    /** 可接宠物类型，逗号分隔：CAT,DOG,OTHER */
    @Column(length = 64)
    private String acceptPetTypes;

    private Integer experienceYears;

    /** 居住证明 / 与宠物合影等凭证，逗号分隔的图片地址 */
    @Column(length = 500)
    private String proofImages;

    @Column(length = 300)
    private String intro;

    /** NONE / PENDING / APPROVED / REJECTED */
    @Column(nullable = false, length = 16)
    private String verifyStatus = "NONE";

    @Column(length = 200)
    private String auditRemark;

    private LocalDateTime auditedAt;

    @Column(nullable = false)
    private Integer creditScore = 100;

    @Column(nullable = false)
    private Integer totalOrders = 0;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
