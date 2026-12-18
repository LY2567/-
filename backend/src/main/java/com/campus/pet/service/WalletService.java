package com.campus.pet.service;

import com.campus.pet.common.BizException;
import com.campus.pet.entity.Wallet;
import com.campus.pet.entity.WalletTxn;
import com.campus.pet.repository.WalletRepository;
import com.campus.pet.repository.WalletTxnRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 钱包与托管资金。金额全部使用 BigDecimal，compareTo 比较，避免浮点误差。
 */
@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final WalletTxnRepository txnRepository;

    public WalletService(WalletRepository walletRepository, WalletTxnRepository txnRepository) {
        this.walletRepository = walletRepository;
        this.txnRepository = txnRepository;
    }

    @Transactional
    public Wallet getOrCreate(Long userId) {
        return walletRepository.findByUserId(userId).orElseGet(() -> {
            Wallet wallet = new Wallet();
            wallet.setUserId(userId);
            return walletRepository.save(wallet);
        });
    }

    public Wallet get(Long userId) {
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new BizException(404, "钱包不存在"));
    }

    public Page<WalletTxn> txns(Long userId, Pageable pageable) {
        return txnRepository.findByUserIdOrderByIdDesc(userId, pageable);
    }

    @Transactional
    public void freeze(Long userId, BigDecimal amount, Long orderId, String remark) {
        Wallet wallet = lock(userId);
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new BizException(400, "钱包余额不足，请先充值后再支付");
        }
        wallet.setBalance(wallet.getBalance().subtract(amount));
        wallet.setFrozen(wallet.getFrozen().add(amount));
        wallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(wallet);
        record(userId, orderId, "FREEZE", amount.negate(), wallet.getBalance(), remark);
    }

    /**
     * 结算时释放托管冻结额（资金直接支付给寄养人，不回到主人余额）。
     */
    @Transactional
    public void releaseFrozen(Long userId, BigDecimal amount, Long orderId, String remark) {
        Wallet wallet = lock(userId);
        if (wallet.getFrozen().compareTo(amount) < 0) {
            throw new BizException(409, "托管资金状态异常，请联系管理员");
        }
        wallet.setFrozen(wallet.getFrozen().subtract(amount));
        wallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(wallet);
        record(userId, orderId, "UNFREEZE", BigDecimal.ZERO, wallet.getBalance(), remark);
    }

    @Transactional
    public void refund(Long userId, BigDecimal amount, Long orderId, String remark) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        Wallet wallet = lock(userId);
        wallet.setBalance(wallet.getBalance().add(amount));
        wallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(wallet);
        record(userId, orderId, "REFUND", amount, wallet.getBalance(), remark);
    }

    @Transactional
    public void income(Long userId, BigDecimal amount, Long orderId, String remark) {
        Wallet wallet = lock(userId);
        wallet.setBalance(wallet.getBalance().add(amount));
        wallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(wallet);
        record(userId, orderId, "INCOME", amount, wallet.getBalance(), remark);
    }

    /**
     * 结算时补收加项费用（如洗澡、送医垫付），从主人余额直接扣。
     */
    @Transactional
    public void charge(Long userId, BigDecimal amount, Long orderId, String remark) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        Wallet wallet = lock(userId);
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new BizException(400, "余额不足以支付加项费用，请先充值");
        }
        wallet.setBalance(wallet.getBalance().subtract(amount));
        wallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(wallet);
        record(userId, orderId, "EXTRA_FEE", amount.negate(), wallet.getBalance(), remark);
    }

    @Transactional
    public void serviceFee(Long userId, BigDecimal amount, Long orderId, String remark) {        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        Wallet wallet = lock(userId);
        wallet.setBalance(wallet.getBalance().subtract(amount));
        wallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(wallet);
        record(userId, orderId, "SERVICE_FEE", amount.negate(), wallet.getBalance(), remark);
    }

    @Transactional
    public Wallet recharge(Long userId, BigDecimal amount) {
        Wallet wallet = lock(userId);
        wallet.setBalance(wallet.getBalance().add(amount));
        wallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(wallet);
        record(userId, null, "RECHARGE", amount, wallet.getBalance(), "模拟充值");
        return wallet;
    }

    @Transactional
    public Wallet withdraw(Long userId, BigDecimal amount) {
        Wallet wallet = lock(userId);
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new BizException(400, "可提现余额不足");
        }
        wallet.setBalance(wallet.getBalance().subtract(amount));
        wallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(wallet);
        record(userId, null, "WITHDRAW", amount.negate(), wallet.getBalance(), "模拟提现");
        return wallet;
    }

    private Wallet lock(Long userId) {
        getOrCreate(userId);
        return walletRepository.findForUpdate(userId)
                .orElseThrow(() -> new BizException(404, "钱包不存在"));
    }

    private void record(Long userId, Long orderId, String type, BigDecimal amount,
                        BigDecimal balanceAfter, String remark) {
        WalletTxn txn = new WalletTxn();
        txn.setUserId(userId);
        txn.setOrderId(orderId);
        txn.setType(type);
        txn.setAmount(amount);
        txn.setBalanceAfter(balanceAfter);
        txn.setRemark(remark);
        txnRepository.save(txn);
    }
}
