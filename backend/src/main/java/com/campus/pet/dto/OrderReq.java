package com.campus.pet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class OrderReq {

    private OrderReq() {
    }

    public record Log(
            LocalDate logDate,

            Boolean feed,
            Boolean water,
            Boolean walk,
            Boolean medicine,

            @Size(max = 100, message = "用药说明不能超过 100 字")
            String medicineNote,

            @Pattern(regexp = "^$|GOOD|NORMAL|LOW", message = "精神状态取值不合法")
            String mood,

            @DecimalMin(value = "0.0", inclusive = false, message = "体重必须大于 0")
            BigDecimal weight,

            @Size(max = 1000, message = "照片地址过长")
            String images,

            @Size(max = 300, message = "日志描述不能超过 300 字")
            String content) {
    }

    public record Abnormal(
            @NotBlank(message = "请选择异常类型")
            @Pattern(regexp = "NOT_EATING|VOMITING|LOST|INJURED|OTHER", message = "异常类型不合法")
            String type,

            @NotBlank(message = "请描述异常情况")
            @Size(min = 5, max = 500, message = "异常描述需在 5-500 字之间")
            String description,

            @Size(max = 1000, message = "照片地址过长")
            String images) {
    }

    public record Handle(
            @NotBlank(message = "请选择处置方式")
            @Pattern(regexp = "CONTINUE|EARLY_END", message = "处置方式只能是继续服务或提前结束")
            String action,

            @Size(max = 300, message = "处置说明不能超过 300 字")
            String remark) {
    }

    public record Handover(
            @NotBlank(message = "请选择交接环节")
            @Pattern(regexp = "SEND|RECEIVE", message = "交接环节只能是送宠或接宠")
            String stage,

            @Size(max = 500, message = "交接照片地址过长")
            String images,

            @Size(max = 300, message = "交接备注不能超过 300 字")
            String note) {
    }

    public record Review(
            @NotNull(message = "请选择评分")
            @Min(value = 1, message = "评分最低 1 星")
            @Max(value = 5, message = "评分最高 5 星")
            Integer score,

            @Size(max = 200, message = "标签不能超过 200 字")
            String tags,

            @Size(max = 300, message = "评价内容不能超过 300 字")
            String content) {
    }

    public record Money(
            @NotNull(message = "请填写金额")
            @DecimalMin(value = "0.01", message = "金额必须大于 0")
            BigDecimal amount) {
    }
}
