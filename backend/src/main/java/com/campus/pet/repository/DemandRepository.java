package com.campus.pet.repository;

import com.campus.pet.entity.Demand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface DemandRepository extends JpaRepository<Demand, Long> {

    @Query("""
            select d from Demand d, Pet p
            where p.id = d.petId
              and d.status = 'PUBLISHED'
              and d.expireAt > :now
              and (:mode = '' or d.mode = :mode)
              and (:species = '' or p.species = :species)
              and (:minPrice is null or d.unitPrice >= :minPrice)
              and (:maxPrice is null or d.unitPrice <= :maxPrice)
              and (:dateFrom is null or d.endDate >= :dateFrom)
              and (:dateTo is null or d.startDate <= :dateTo)
            """)
    Page<Demand> search(@Param("mode") String mode,
                        @Param("species") String species,
                        @Param("minPrice") BigDecimal minPrice,
                        @Param("maxPrice") BigDecimal maxPrice,
                        @Param("dateFrom") LocalDate dateFrom,
                        @Param("dateTo") LocalDate dateTo,
                        @Param("now") LocalDateTime now,
                        Pageable pageable);

    List<Demand> findByOwnerIdOrderByIdDesc(Long ownerId);

    long countByStatus(String status);

    long countByPetId(Long petId);

    long countByOwnerId(Long ownerId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Demand d set d.status = 'MATCHED'
            where d.id = :id and d.ownerId = :ownerId and d.status = 'PUBLISHED' and d.expireAt > :now
            """)
    int match(@Param("id") Long id, @Param("ownerId") Long ownerId, @Param("now") LocalDateTime now);
}
