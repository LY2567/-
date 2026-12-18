package com.campus.pet.controller;

import com.campus.pet.common.ApiResponse;
import com.campus.pet.common.PageResult;
import com.campus.pet.common.RequireRole;
import com.campus.pet.dto.OrderReq;
import com.campus.pet.dto.OrderVO;
import com.campus.pet.dto.ReviewVO;
import com.campus.pet.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ApiResponse<PageResult<OrderVO.Item>> mine(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "8") int size) {
        return ApiResponse.ok(orderService.mine(status, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderVO.Detail> detail(@PathVariable Long id) {
        return ApiResponse.ok(orderService.detail(id));
    }

    @PostMapping("/{id}/pay")
    @RequireRole("OWNER")
    public ApiResponse<OrderVO.Item> pay(@PathVariable Long id) {
        return ApiResponse.ok(orderService.pay(id));
    }

    @PostMapping("/{id}/start")
    @RequireRole("OWNER")
    public ApiResponse<OrderVO.Item> start(@PathVariable Long id) {
        return ApiResponse.ok(orderService.start(id));
    }

    @PostMapping("/{id}/logs")
    @RequireRole("SITTER")
    public ApiResponse<OrderVO.LogItem> addLog(@PathVariable Long id, @Valid @RequestBody OrderReq.Log req) {
        return ApiResponse.ok(orderService.addLog(id, req));
    }

    @PostMapping("/{id}/abnormal")
    @RequireRole("SITTER")
    public ApiResponse<OrderVO.AbnormalItem> reportAbnormal(@PathVariable Long id,
                                                            @Valid @RequestBody OrderReq.Abnormal req) {
        return ApiResponse.ok(orderService.reportAbnormal(id, req));
    }

    @PostMapping("/{id}/abnormal/handle")
    @RequireRole("OWNER")
    public ApiResponse<OrderVO.Detail> handleAbnormal(@PathVariable Long id,
                                                      @Valid @RequestBody OrderReq.Handle req) {
        return ApiResponse.ok(orderService.handleAbnormal(id, req));
    }

    @PostMapping("/{id}/handover")
    public ApiResponse<OrderVO.Item> handover(@PathVariable Long id, @Valid @RequestBody OrderReq.Handover req) {
        return ApiResponse.ok(orderService.handover(id, req));
    }

    @PostMapping("/{id}/finish")
    @RequireRole("OWNER")
    public ApiResponse<OrderVO.Detail> finish(@PathVariable Long id) {
        return ApiResponse.ok(orderService.finish(id));
    }

    @PostMapping("/{id}/review")
    public ApiResponse<ReviewVO.Item> review(@PathVariable Long id, @Valid @RequestBody OrderReq.Review req) {
        return ApiResponse.ok(orderService.review(id, req));
    }
}
