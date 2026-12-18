package com.campus.pet.repository;

import com.campus.pet.entity.AbnormalReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AbnormalReportRepository extends JpaRepository<AbnormalReport, Long> {

    List<AbnormalReport> findByOrderIdOrderByCreatedAtDesc(Long orderId);

    List<AbnormalReport> findByStatusOrderByCreatedAtAsc(String status);

    Optional<AbnormalReport> findFirstByOrderIdAndStatusOrderByCreatedAtDesc(Long orderId, String status);

    long countByStatus(String status);

    long countByOrderId(Long orderId);
}
