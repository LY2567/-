package com.campus.pet.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public final class SitterReq {

    private SitterReq() {
    }

    public record Apply(
            @NotBlank(message = "请选择居住情况")
            @Size(max = 24)
            String livingType,

            @NotNull(message = "请选择可接宠物类型")
            @Size(min = 1, message = "至少选择一种可接宠物")
            String[] acceptPetTypes,

            @NotNull(message = "请填写寄养经验年限")
            @Min(value = 0, message = "经验年限不能为负数")
            @Max(value = 30, message = "经验年限不合法")
            Integer experienceYears,

            @NotBlank(message = "请上传居住证明或与宠物的合影")
            String proofImages,

            @Size(max = 300, message = "自我介绍不能超过 300 字")
            String intro) {
    }

    public record Audit(
            @NotNull(message = "请选择审核结果") Boolean approved,
            @Size(max = 200, message = "审核意见不能超过 200 字") String remark) {
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProfileVO {
        private Long userId;
        private String username;
        private String nickname;
        private String phone;
        private String livingType;
        private String acceptPetTypes;
        private Integer experienceYears;
        private String proofImages;
        private String intro;
        private String verifyStatus;
        private String auditRemark;
        private Integer creditScore;
        private Integer totalOrders;
        private LocalDateTime auditedAt;
        private long reviewCount;
    }
}
