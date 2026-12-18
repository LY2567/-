package com.campus.pet.repository;

import com.campus.pet.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    Optional<Application> findByDemandIdAndSitterId(Long demandId, Long sitterId);

    List<Application> findByDemandIdOrderByCreatedAtAsc(Long demandId);

    List<Application> findBySitterIdOrderByCreatedAtDesc(Long sitterId);

    long countByDemandId(Long demandId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Application a set a.status = 'REJECTED' where a.demandId = :demandId and a.id <> :keepId and a.status = 'PENDING'")
    int rejectOthers(@Param("demandId") Long demandId, @Param("keepId") Long keepId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Application a set a.status = 'SELECTED' where a.id = :id and a.status = 'PENDING'")
    int markSelected(@Param("id") Long id);
}
