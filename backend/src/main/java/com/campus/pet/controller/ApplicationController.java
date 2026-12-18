package com.campus.pet.controller;

import com.campus.pet.common.ApiResponse;
import com.campus.pet.common.RequireRole;
import com.campus.pet.dto.ApplicationVO;
import com.campus.pet.dto.OrderVO;
import com.campus.pet.service.ApplicationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping("/mine")
    @RequireRole("SITTER")
    public ApiResponse<List<ApplicationVO.Item>> mine() {
        return ApiResponse.ok(applicationService.mine());
    }

    /**
     * 撮合选定：一次事务完成「锁需求 + 拒他人 + 生成订单」。
     */
    @PostMapping("/{id}/select")
    @RequireRole("OWNER")
    public ApiResponse<OrderVO.Item> select(@PathVariable Long id) {
        return ApiResponse.ok(applicationService.select(id));
    }
}
