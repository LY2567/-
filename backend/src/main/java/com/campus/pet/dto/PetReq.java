package com.campus.pet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PetReq(
        @NotBlank(message = "请填写宠物名字")
        @Size(max = 32, message = "名字不能超过 32 个字符")
        String name,

        @NotBlank(message = "请选择宠物类型")
        @Pattern(regexp = "CAT|DOG|OTHER", message = "宠物类型只能是 CAT / DOG / OTHER")
        String species,

        @Size(max = 32, message = "品种不能超过 32 个字符")
        String breed,

        LocalDate birthday,

        @DecimalMin(value = "0.0", inclusive = false, message = "体重必须大于 0")
        BigDecimal weight,

        Boolean vaccinated,

        Boolean sterilized,

        @Size(max = 200, message = "过敏史不能超过 200 字")
        String allergy,

        @Size(max = 200, message = "用药说明不能超过 200 字")
        String medicine,

        @Size(max = 100, message = "性格标签不能超过 100 字")
        String personalityTags,

        String avatar,

        String images) {
}
