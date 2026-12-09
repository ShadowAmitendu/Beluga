package com.beluga.beluga.dto;

import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;

public final class CommonDtos {

    private CommonDtos() {}

    public record AddressDto(
            @NotBlank String addressLine,
            @NotBlank String city,
            @NotBlank String district,
            @NotBlank String state,
            @NotBlank String pincode
    ) {}

    public record CareerRoleDto(
            String id,
            String title,
            String description,
            List<String> requiredSkills,
            BigDecimal payLpa,
            BigDecimal minPayLpa,
            BigDecimal maxPayLpa,
            BigDecimal experienceYears
    ) {}

    public record PaginatedResponse<T>(
            List<T> items,
            int page,
            int size,
            long totalItems,
            int totalPages
    ) {
        public static <T> PaginatedResponse<T> from(Page<T> pageData) {
            return new PaginatedResponse<>(
                    pageData.getContent(),
                    pageData.getNumber() + 1,
                    pageData.getSize(),
                    pageData.getTotalElements(),
                    pageData.getTotalPages()
            );
        }
    }
}
