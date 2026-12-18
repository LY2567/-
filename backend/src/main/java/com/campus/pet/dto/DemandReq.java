package com.campus.pet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class DemandReq {

    private DemandReq() {
    }

    public record Publish(
            @NotBlank(message = "请选择服务模式")
            @Pattern(regexp = "BOARDING|DROP_IN", message = "服务模式只能是寄养或上门代喂")
            String mode,

            @NotNull(message = "请选择宠物")
            Long petId,

            @NotNull(message = "请选择开始日期")
            @FutureOrPresent(message = "开始日期不能早于今天")
            LocalDate startDate,

            @NotNull(message = "请选择结束日期")
            LocalDate endDate,

            @NotNull(message = "请填写每天单价")
            @DecimalMin(value = "1.0", message = "单价至少为 1 元")
            BigDecimal unitPrice,

            @Size(max = 500, message = "特殊要求不能超过 500 字")
            String requirements,

            @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "紧急联系电话格式不正确")
            String contactPhone) {
    }
}
