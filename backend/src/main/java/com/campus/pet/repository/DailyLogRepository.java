package com.campus.pet.repository;

import com.campus.pet.entity.DailyLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyLogRepository extends JpaRepository<DailyLog, Long> {

    Optional<DailyLog> findByOrderIdAndLogDate(Long orderId, LocalDate logDate);

    List<DailyLog> findByOrderIdOrderByLogDateAsc(Long orderId);

    long countByOrderId(Long orderId);

    long countByOrderIdAndMakeupTrue(Long orderId);

    boolean existsByOrderIdAndLogDate(Long orderId, LocalDate logDate);
}
