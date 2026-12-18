package com.campus.pet.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class ApplicationVO {

    private ApplicationVO() {
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        private Long id;
        private Long demandId;
        private String demandNo;
        private String mode;
        private String demandStatus;
        private String petName;
        private String petSpecies;
        private String petAvatar;
        private LocalDate startDate;
        private LocalDate endDate;
        private BigDecimal unitPrice;
        private Long sitterId;
        private String sitterName;
        private String sitterAvatar;
        private String message;
        private String status;
        private LocalDateTime createdAt;
        private String livingType;
        private String acceptPetTypes;
        private Integer experienceYears;
        private Integer creditScore;
        private Integer totalOrders;
        private String verifyStatus;
        private String intro;
        private long reviewCount;
        private Double avgScore;
    }
}
