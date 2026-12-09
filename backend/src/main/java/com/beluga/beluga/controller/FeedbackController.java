package com.beluga.beluga.controller;

import com.beluga.beluga.dto.FeedbackDtos;
import com.beluga.beluga.service.FeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    @GetMapping("/feedback")
    public ResponseEntity<List<FeedbackDtos.FeedbackDto>> listFeedback() {
        return ResponseEntity.ok(feedbackService.listFeedback());
    }

    @PostMapping("/feedback")
    public ResponseEntity<FeedbackDtos.FeedbackDto> submitFeedback(
            @Valid @RequestBody FeedbackDtos.CreateFeedbackRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(feedbackService.submitFeedback(request));
    }

    @GetMapping("/courses/{courseId}/reviews")
    public ResponseEntity<List<FeedbackDtos.CourseReviewDto>> listCourseReviews(@PathVariable Long courseId) {
        return ResponseEntity.ok(feedbackService.listCourseReviews(courseId));
    }

    @PostMapping("/courses/{courseId}/reviews")
    public ResponseEntity<FeedbackDtos.CourseReviewDto> submitCourseReview(
            @PathVariable Long courseId,
            @Valid @RequestBody FeedbackDtos.CreateCourseReviewRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(feedbackService.submitCourseReview(courseId, request));
    }
}
