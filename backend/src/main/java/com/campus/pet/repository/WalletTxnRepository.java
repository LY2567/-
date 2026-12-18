package com.campus.pet.repository;

import com.campus.pet.entity.WalletTxn;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletTxnRepository extends JpaRepository<WalletTxn, Long> {

    Page<WalletTxn> findByUserIdOrderByIdDesc(Long userId, Pageable pageable);

    boolean existsByOrderIdAndType(Long orderId, String type);

    long countByOrderId(Long orderId);
}
