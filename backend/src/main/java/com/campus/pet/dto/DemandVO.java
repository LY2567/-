package com.campus.pet.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class DemandVO {

    private DemandVO() {
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        private Long id;
        private String demandNo;
        private Long ownerId;
        private String ownerName;
        private String ownerAvatar;
        private Long petId;
        private String petName;
        private String petSpecies;
        private String petBreed;
        private String petAvatar;
        private Integer petAge;
        private String mode;
        private LocalDate startDate;
        private LocalDate endDate;
        private Integer days;
        private BigDecimal unitPrice;
        private BigDecimal totalAmount;
        private String requirements;
        private String contactPhone;
        private String status;
        private LocalDateTime expireAt;
        private LocalDateTime createdAt;
        private long applicationCount;
        private boolean applied;
        private String myApplicationStatus;
        private boolean mine;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Detail {
        private Item demand;
        private PetInfo pet;
        private UserInfo owner;
        private List<ApplicationVO.Item> applications;
        private ApplicationVO.Item myApplication;
        private boolean canApply;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PetInfo {
        private Long id;
        private String name;
        private String species;
        private String breed;
        private LocalDate birthday;
        private BigDecimal weight;
        private Boolean vaccinated;
        private Boolean sterilized;
        private String allergy;
        private String medicine;
        private String personalityTags;
        private String avatar;
        private String images;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        private Long id;
        private String username;
        private String nickname;
        private String avatar;
    }
}
