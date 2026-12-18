package com.campus.pet.controller;

import com.campus.pet.common.ApiResponse;
import com.campus.pet.dto.AuthReq;
import com.campus.pet.dto.AuthVO;
import com.campus.pet.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ApiResponse<AuthVO.LoginVO> register(@Valid @RequestBody AuthReq.Register req) {
        return ApiResponse.ok(authService.register(req));
    }

    @PostMapping("/login")
    public ApiResponse<AuthVO.LoginVO> login(@Valid @RequestBody AuthReq.Login req) {
        return ApiResponse.ok(authService.login(req));
    }

    @GetMapping("/me")
    public ApiResponse<AuthVO.UserVO> me() {
        return ApiResponse.ok(authService.me());
    }

    @PutMapping("/me")
    public ApiResponse<AuthVO.UserVO> updateMe(@RequestBody ProfileUpdate req) {
        return ApiResponse.ok(authService.updateProfile(req.nickname(), req.avatar(), req.phone()));
    }

    public record ProfileUpdate(String nickname, String avatar, String phone) {
    }
}
