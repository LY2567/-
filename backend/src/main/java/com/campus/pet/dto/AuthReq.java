package com.campus.pet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 认证相关请求体
 */
public final class AuthReq {

    private AuthReq() {
    }

    public record Register(
            @NotBlank(message = "用户名不能为空")
            @Size(min = 4, max = 20, message = "用户名长度需在 4-20 位之间")
            @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字和下划线")
            String username,

            @NotBlank(message = "密码不能为空")
            @Size(min = 6, max = 32, message = "密码长度需在 6-32 位之间")
            String password,

            @NotBlank(message = "手机号不能为空")
            @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号")
            String phone,

            @NotBlank(message = "请选择角色")
            @Pattern(regexp = "OWNER|SITTER", message = "角色只能是 OWNER 或 SITTER")
            String role,

            @Size(max = 32, message = "昵称不能超过 32 个字符")
            String nickname) {
    }

    public record Login(
            @NotBlank(message = "用户名不能为空") String username,
            @NotBlank(message = "密码不能为空") String password) {
    }
}
