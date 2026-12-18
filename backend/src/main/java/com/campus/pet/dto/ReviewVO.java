package com.campus.pet.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public final class ReviewVO {

    private ReviewVO() {
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        private Long id;
        private Long orderId;
        private Long fromUserId;
        private String fromUserName;
        private Long toUserId;
        private String toUserName;
        private Integer score;
        private String tags;
        private String content;
        private LocalDateTime createdAt;
    }
}
