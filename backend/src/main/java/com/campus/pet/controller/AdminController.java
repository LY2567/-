package com.campus.pet.controller;

import com.campus.pet.common.ApiResponse;
import com.campus.pet.common.RequireRole;
import com.campus.pet.dto.AdminVO;
import com.campus.pet.dto.OrderVO;
import com.campus.pet.dto.SitterReq;
import com.campus.pet.dto.StatsVO;
import com.campus.pet.service.AdminService;
import com.campus.pet.service.OrderService;
import com.campus.pet.service.SitterService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequireRole("ADMIN")
public class AdminController {

    private final AdminService adminService;
    private final SitterService sitterService;
    private final OrderService orderService;

    public AdminController(AdminService adminService, SitterService sitterService, OrderService orderService) {
        this.adminService = adminService;
        this.sitterService = sitterService;
        this.orderService = orderService;
    }

    @GetMapping("/sitters")
    public ApiResponse<List<SitterReq.ProfileVO>> sitters(@RequestParam(required = false) String status) {
        return ApiResponse.ok(sitterService.listByStatus(status));
    }

    @PostMapping("/sitters/{userId}/audit")
    public ApiResponse<SitterReq.ProfileVO> audit(@PathVariable Long userId,
                                                  @Valid @RequestBody SitterReq.Audit req) {
        return ApiResponse.ok(sitterService.audit(userId, req));
    }

    @GetMapping("/stats/overview")
    public ApiResponse<StatsVO.Overview> overview() {
        return ApiResponse.ok(adminService.overview());
    }

    @GetMapping("/users")
    public ApiResponse<List<AdminVO.UserRow>> users() {
        return ApiResponse.ok(adminService.users());
    }

    @PostMapping("/users/{id}/status")
    public ApiResponse<Void> setUserStatus(@PathVariable Long id, @RequestBody UserStatusReq req) {
        adminService.setUserStatus(id, req.status());
        return ApiResponse.ok();
    }

    @GetMapping("/abnormals")
    public ApiResponse<List<AdminVO.AbnormalCase>> abnormals() {
        return ApiResponse.ok(adminService.abnormalCases());
    }

    @GetMapping("/orders")
    public ApiResponse<List<OrderVO.Item>> orders() {
        return ApiResponse.ok(orderService.listForAdmin());
    }

    @PostMapping("/orders/{id}/arbitrate")
    public ApiResponse<OrderVO.Detail> arbitrate(@PathVariable Long id,
                                                 @Valid @RequestBody OrderReqHandle req) {
        adminService.arbitrate(id, req.action(), req.remark());
        return ApiResponse.ok(orderService.detail(id));
    }

    public record UserStatusReq(String status) {
    }

    public record OrderReqHandle(String action, String remark) {
    }
}
