package com.campus.pet.repository;

import com.campus.pet.entity.SitterProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SitterProfileRepository extends JpaRepository<SitterProfile, Long> {

    Optional<SitterProfile> findByUserId(Long userId);

    List<SitterProfile> findByVerifyStatusOrderByCreatedAtDesc(String verifyStatus);

    long countByVerifyStatus(String verifyStatus);
}
