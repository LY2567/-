package com.campus.pet.service;

import com.campus.pet.dto.ReviewVO;
import com.campus.pet.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ViewAssembler assembler;

    public ReviewService(ReviewRepository reviewRepository, ViewAssembler assembler) {
        this.reviewRepository = reviewRepository;
        this.assembler = assembler;
    }

    public List<ReviewVO.Item> received(Long userId) {
        return reviewRepository.findByToUserIdOrderByIdDesc(userId).stream()
                .map(assembler::reviewItem)
                .toList();
    }
}
