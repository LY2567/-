package com.campus.pet.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class OrderVO {

    private OrderVO() {
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        private Long id;
        private String orderNo;
        private Long demandId;
        private Long ownerId;
        private String ownerName;
        private String ownerAvatar;
        private Long sitterId;
        private String sitterName;
        private String sitterAvatar;
        private Long petId;
        private String petName;
        private String petSpecies;
        private String petAvatar;
        private String mode;
        private LocalDate startDate;
        private LocalDate endDate;
        private Integer days;
        private Integer actualDays;
        private BigDecimal unitPrice;
        private BigDecimal extraFee;
        private BigDecimal serviceFee;
        private BigDecimal amount;
        private String status;
        private LocalDateTime payTime;
        private LocalDateTime startTime;
        private LocalDateTime finishTime;
        private LocalDateTime sendTime;
        private LocalDateTime receiveTime;
        private String sendImages;
        private String receiveImages;
        private String handoverNote;
        private String remark;
        private LocalDateTime createdAt;
        private long logCount;
        private boolean reviewed;
        private boolean mine;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Detail {
        private Item order;
        private DemandVO.PetInfo pet;
        private DemandVO.UserInfo owner;
        private DemandVO.UserInfo sitter;
        private SitterInfo sitterInfo;
        private List<LogItem> logs;
        private List<AbnormalItem> abnormals;
        private List<ReviewVO.Item> reviews;
        private List<TimelineItem> timeline;
        private Map<String, Boolean> actions;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SitterInfo {
        private String livingType;
        private String acceptPetTypes;
        private Integer experienceYears;
        private Integer creditScore;
        private Integer totalOrders;
        private String verifyStatus;
        private String intro;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LogItem {
        private Long id;
        private LocalDate logDate;
        private Boolean feed;
        private Boolean water;
        private Boolean walk;
        private Boolean medicine;
        private String medicineNote;
        private String mood;
        private BigDecimal weight;
        private String images;
        private String content;
        private Boolean makeup;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AbnormalItem {
        private Long id;
        private String type;
        private String description;
        private String images;
        private String status;
        private String handleAction;
        private String handleRemark;
        private LocalDateTime handledAt;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimelineItem {
        private LocalDateTime time;
        private String title;
        private String description;
        private String type;
    }
}
