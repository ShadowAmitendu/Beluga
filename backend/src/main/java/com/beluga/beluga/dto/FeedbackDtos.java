package com.beluga.beluga.dto;

import com.beluga.beluga.domain.enums.FeedbackStatus;
import com.beluga.beluga.domain.enums.FeedbackTargetType;
import com.beluga.beluga.domain.enums.FeedbackType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public final class FeedbackDtos {

    private FeedbackDtos() {}

    public record FeedbackDto(
            String id,
            String userId,
            String userEmail,
            FeedbackType feedbackType,
            FeedbackTargetType targetType,
            String targetId,
            String content,
            FeedbackStatus status,
            Instant createdAt
    ) {}

    public record CreateFeedbackRequest(
            @NotNull FeedbackType feedbackType,
            FeedbackTargetType targetType,
            Long targetId,
            @NotBlank String content
    ) {}

    public record CourseReviewDto(
            String id,
            String studentId,
            String studentName,
            String courseId,
            short rating,
            String comment,
            Instant createdAt
    ) {}

    public record CreateCourseReviewRequest(
            @Min(1) @Max(5) short rating,
            String comment
    ) {}
}
