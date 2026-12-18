package com.campus.pet.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

public final class StatsVO {

    private StatsVO() {
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Overview {
        private long userCount;
        private long ownerCount;
        private long sitterCount;
        private long orderCount;
        private long completedCount;
        private long boardingCount;
        private BigDecimal boardingAmount;
        private BigDecimal serviceFee;
        private long pendingSitters;
        private long pendingAbnormals;
        private double logOnTimeRate;
        private double abnormalRate;
        private List<NameValue> speciesDistribution;
        private List<NameValue> statusDistribution;
        private List<TrendPoint> trend;
    }

    public record NameValue(String name, long value) {
    }

    public record TrendPoint(String date, long count, BigDecimal amount) {
    }
}
