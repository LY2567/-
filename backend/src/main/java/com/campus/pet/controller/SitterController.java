package com.campus.pet.controller;

import com.campus.pet.common.ApiResponse;
import com.campus.pet.common.RequireRole;
import com.campus.pet.dto.SitterReq;
import com.campus.pet.service.SitterService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sitter")
public class SitterController {

    private final SitterService sitterService;

    public SitterController(SitterService sitterService) {
        this.sitterService = sitterService;
    }

    @PostMapping("/apply")
    @RequireRole("SITTER")
    public ApiResponse<SitterReq.ProfileVO> apply(@Valid @RequestBody SitterReq.Apply req) {
        return ApiResponse.ok(sitterService.apply(req));
    }

    @GetMapping("/me")
    @RequireRole("SITTER")
    public ApiResponse<SitterReq.ProfileVO> mine() {
        return ApiResponse.ok(sitterService.mine());
    }
}
