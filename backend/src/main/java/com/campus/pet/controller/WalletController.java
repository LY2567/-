package com.campus.pet.controller;

import com.campus.pet.common.ApiResponse;
import com.campus.pet.common.PageResult;
import com.campus.pet.common.UserContext;
import com.campus.pet.dto.OrderReq;
import com.campus.pet.entity.Wallet;
import com.campus.pet.entity.WalletTxn;
import com.campus.pet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping
    public ApiResponse<Wallet> wallet() {
        return ApiResponse.ok(walletService.getOrCreate(UserContext.requireUserId()));
    }

    @GetMapping("/txns")
    public ApiResponse<PageResult<WalletTxn>> txns(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = UserContext.requireUserId();
        int sizeValue = Math.min(Math.max(size, 1), 50);
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), sizeValue);
        Page<WalletTxn> result = walletService.txns(userId, pageable);
        return ApiResponse.ok(PageResult.of(result));
    }

    @PostMapping("/recharge")
    public ApiResponse<Wallet> recharge(@Valid @RequestBody OrderReq.Money req) {
        return ApiResponse.ok(walletService.recharge(UserContext.requireUserId(), req.amount()));
    }

    @PostMapping("/withdraw")
    public ApiResponse<Wallet> withdraw(@Valid @RequestBody OrderReq.Money req) {
        return ApiResponse.ok(walletService.withdraw(UserContext.requireUserId(), req.amount()));
    }
}
