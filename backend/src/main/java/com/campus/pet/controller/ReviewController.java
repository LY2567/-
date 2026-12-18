package com.campus.pet.controller;

import com.campus.pet.common.ApiResponse;
import com.campus.pet.common.UserContext;
import com.campus.pet.dto.ReviewVO;
import com.campus.pet.service.ReviewService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/received")
    public ApiResponse<List<ReviewVO.Item>> received() {
        return ApiResponse.ok(reviewService.received(UserContext.requireUserId()));
    }
}
