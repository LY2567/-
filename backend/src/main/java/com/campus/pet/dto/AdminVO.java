package com.campus.pet.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public final class AdminVO {

    private AdminVO() {
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserRow {
        private Long id;
        private String username;
        private String nickname;
        private String phone;
        private String role;
        private String status;
        private LocalDateTime createdAt;
        private String verifyStatus;
        private Integer totalOrders;
        private Integer creditScore;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AbnormalCase {
        private Long reportId;
        private Long orderId;
        private String orderNo;
        private String petName;
        private String ownerName;
        private String sitterName;
        private String type;
        private String description;
        private String images;
        private String status;
        private LocalDateTime createdAt;
        private long hoursPending;
    }
}
