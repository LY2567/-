package com.campus.pet.repository;

import com.campus.pet.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByOrderIdOrderByIdAsc(Long orderId);

    Optional<Review> findByOrderIdAndFromUserId(Long orderId, Long fromUserId);

    List<Review> findByToUserIdOrderByIdDesc(Long toUserId);

    long countByToUserId(Long toUserId);
}
