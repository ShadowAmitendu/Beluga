package com.beluga.beluga.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.List;

public final class AdminDtos {

    private AdminDtos() {}

    public record PendingProviderDto(
            ProviderDtos.ProviderProfileDto profile,
            Instant submittedAt
    ) {}

    public record RejectOrKickRequest(
            @NotBlank String reason
    ) {}

    public record AdminProviderSnapshotDto(
            ProviderDtos.ProviderProfileDto profile,
            long runningCoursesCount,
            long discontinuedCoursesCount,
            double avgRating,
            long enlistedStudentsCount,
            Instant joinedAt
    ) {}

    public record AdminStudentDetailDto(
            StudentDtos.StudentProfileDto profile,
            Instant createdAt,
            Instant updatedAt,
            List<StudentDtos.StudentEnrollmentDto> enrollments
    ) {}

    public record KickedProviderDto(
            String providerId,
            String name,
            String ownerName,
            Instant removedAt,
            String removedByAdminId,
            String reason
    ) {}

    public record KickedStudentDto(
            String studentId,
            String name,
            Instant removedAt,
            String removedByAdminId,
            String reason
    ) {}
}
