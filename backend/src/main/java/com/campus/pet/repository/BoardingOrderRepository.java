package com.campus.pet.repository;

import com.campus.pet.entity.BoardingOrder;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BoardingOrderRepository extends JpaRepository<BoardingOrder, Long> {

    Optional<BoardingOrder> findByDemandId(Long demandId);

    Page<BoardingOrder> findByOwnerIdOrderByIdDesc(Long ownerId, Pageable pageable);

    Page<BoardingOrder> findBySitterIdOrderByIdDesc(Long sitterId, Pageable pageable);

    Page<BoardingOrder> findByOwnerIdAndStatusOrderByIdDesc(Long ownerId, String status, Pageable pageable);

    Page<BoardingOrder> findBySitterIdAndStatusOrderByIdDesc(Long sitterId, String status, Pageable pageable);

    List<BoardingOrder> findByStatus(String status);

    List<BoardingOrder> findAllByOrderByIdDesc();

    long countByStatus(String status);

    long countByPetId(Long petId);

    long countBySitterId(Long sitterId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from BoardingOrder o where o.id = :id")
    Optional<BoardingOrder> findForUpdate(@Param("id") Long id);

    @Query("select coalesce(sum(o.amount), 0) from BoardingOrder o where o.status in ('PAID','BOARDING','ABNORMAL','HANDOVER','COMPLETED','EARLY_ENDED')")
    BigDecimal sumBoardingAmount();

    @Query("select coalesce(sum(o.serviceFee), 0) from BoardingOrder o where o.status in ('COMPLETED','EARLY_ENDED')")
    BigDecimal sumServiceFee();

    @Query("select o from BoardingOrder o where o.status = 'ABNORMAL' and o.id in (select r.orderId from AbnormalReport r where r.status <> 'HANDLED')")
    List<BoardingOrder> findAbnormalOrders();

    List<BoardingOrder> findByStatusAndStartTimeIsNull(String status);

    long countByCreatedAtAfter(LocalDateTime time);
}
