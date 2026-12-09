package com.beluga.beluga.dto;

import com.beluga.beluga.domain.enums.CourseStatus;
import com.beluga.beluga.domain.enums.ProviderType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public final class ProviderDtos {

    private ProviderDtos() {}

    public record ProviderProfileDto(
            String id,
            String email,
            String name,
            String ownerName,
            ProviderType providerType,
            String primaryPhone,
            String secondaryPhone,
            String websiteUrl,
            CommonDtos.AddressDto address
    ) {}

    public record UpdateProviderProfileRequest(
            String name,
            String ownerName,
            ProviderType providerType,
            String primaryPhone,
            String secondaryPhone,
            String websiteUrl,
            @Valid CommonDtos.AddressDto address
    ) {}

    public record CourseVideoDto(
            String id,
            String title,
            int orderIndex,
            String fileName,
            String videoUrl,
            long sizeBytes,
            String durationLabel
    ) {}

    public record CourseMaterialDto(
            String id,
            String title,
            String fileName,
            String fileUrl,
            long sizeBytes
    ) {}

    public record EnlistedStudentDto(
            String id,
            StudentDtos.StudentProfileDto profile,
            Instant enrolledAt,
            int progressPercent,
            Integer rating,
            String comment,
            String status,
            String kickReason,
            Instant kickedAt
    ) {}

    public record CourseDto(
            String id,
            String providerId,
            String providerName,
            String name,
            String description,
            String level,
            int durationDays,
            double avgRating,
            CourseStatus status,
            List<String> skills,
            String certificatePdfUrl,
            String certificateFileName,
            Long certificateSizeBytes,
            List<CourseMaterialDto> materials,
            List<CourseVideoDto> videos,
            long enlistedCount,
            boolean providerUntrusted,
            String trustAlertMessage
    ) {}

    public record CreateCourseRequest(
            @NotBlank String name,
            @NotBlank String description,
            @NotBlank String level,
            @Min(1) @Max(3650) int durationDays,
            List<String> skills,
            List<Long> trainerIds
    ) {}

    public record AddMaterialRequest(
            @NotBlank String title,
            @NotBlank String fileName,
            @NotBlank String fileUrl,
            @Min(1) long sizeBytes
    ) {}

    public record AddVideoRequest(
            @NotBlank String title,
            @NotBlank String fileName,
            @NotBlank String videoUrl,
            @Min(1) @Max(209715199) long sizeBytes,
            String durationLabel
    ) {}

    public record ReorderVideosRequest(
            @NotEmpty List<Long> orderedVideoIds
    ) {}

    public record KickStudentRequest(
            @NotBlank String reason
    ) {}

    public record TrainerDto(
            String id,
            String name,
            String qualifications,
            String primaryPhone,
            String secondaryPhone,
            CommonDtos.AddressDto address,
            List<String> courseIds,
            double avgRating
    ) {}

    public record CreateTrainerRequest(
            @NotBlank String name,
            @NotBlank String qualifications,
            @NotBlank String primaryPhone,
            String secondaryPhone,
            @NotNull @Valid CommonDtos.AddressDto address
    ) {}
}
