package com.beluga.beluga.controller;

import com.beluga.beluga.domain.entity.Course;
import com.beluga.beluga.domain.enums.AccountStatus;
import com.beluga.beluga.domain.enums.ApprovalStatus;
import com.beluga.beluga.domain.enums.CourseStatus;
import com.beluga.beluga.domain.enums.UserRole;
import com.beluga.beluga.dto.AdminDtos;
import com.beluga.beluga.dto.CommonDtos;
import com.beluga.beluga.dto.ProviderDtos;
import com.beluga.beluga.exception.ApiException;
import com.beluga.beluga.repository.CareerRoleRepository;
import com.beluga.beluga.repository.CourseProviderRepository;
import com.beluga.beluga.repository.CourseRepository;
import com.beluga.beluga.repository.EnrollmentRepository;
import com.beluga.beluga.repository.UserRepository;
import com.beluga.beluga.service.AdminService;
import com.beluga.beluga.service.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PublicController {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final CourseProviderRepository providerRepository;
    private final CareerRoleRepository careerRoleRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AdminService adminService;
    private final DtoMapper mapper;

    @GetMapping("/public/highlights")
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Long>> highlights() {
        return ResponseEntity.ok(Map.of(
                "activeStudents", userRepository.countByRoleAndStatus(UserRole.STUDENT, AccountStatus.ACTIVE),
                "approvedProviders", userRepository.countByRoleAndStatus(UserRole.COURSE_PROVIDER, AccountStatus.ACTIVE),
                "availableCourses", courseRepository.countByStatus(CourseStatus.AVAILABLE),
                "careerRoles", careerRoleRepository.count(),
                "totalEnrollments", enrollmentRepository.count()
        ));
    }

    @GetMapping("/roles")
    @Transactional(readOnly = true)
    public ResponseEntity<List<CommonDtos.CareerRoleDto>> listRoles(
            @RequestParam(required = false) BigDecimal minPayLpa,
            @RequestParam(required = false) BigDecimal maxPayLpa,
            @RequestParam(required = false) BigDecimal minExp,
            @RequestParam(required = false) BigDecimal maxExp,
            @RequestParam(required = false) String search
    ) {
        String cleanSearch = search != null && !search.isBlank() ? search.trim() : null;
        return ResponseEntity.ok(
                careerRoleRepository.searchRoles(minPayLpa, maxPayLpa, minExp, maxExp, cleanSearch).stream()
                        .map(mapper::toCareerRoleDto)
                        .toList()
        );
    }

    @GetMapping("/courses")
    @Transactional(readOnly = true)
    public ResponseEntity<CommonDtos.PaginatedResponse<ProviderDtos.CourseDto>> listCourses(
            @RequestParam(required = false) Long providerId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String skill,
            @RequestParam(defaultValue = "AVAILABLE") CourseStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        int safePage = Math.max(0, page - 1);
        int safeSize = Math.min(Math.max(1, size), 100);
        Page<ProviderDtos.CourseDto> result = courseRepository.searchCourses(
                status,
                providerId,
                skill != null && !skill.isBlank() ? skill.trim() : null,
                search != null && !search.isBlank() ? search.trim() : null,
                PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"))
        ).map(mapper::toCourseDto);
        return ResponseEntity.ok(CommonDtos.PaginatedResponse.from(result));
    }

    @GetMapping("/courses/{courseId}")
    @Transactional(readOnly = true)
    public ResponseEntity<ProviderDtos.CourseDto> getCourse(@PathVariable Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> ApiException.notFound("Course not found."));
        return ResponseEntity.ok(mapper.toCourseDto(course));
    }

    @GetMapping("/providers")
    @Transactional(readOnly = true)
    public ResponseEntity<CommonDtos.PaginatedResponse<ProviderDtos.ProviderProfileDto>> listProviders(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        int safePage = Math.max(0, page - 1);
        int safeSize = Math.min(Math.max(1, size), 100);
        Page<ProviderDtos.ProviderProfileDto> result = providerRepository.searchProviders(
                ApprovalStatus.APPROVED,
                AccountStatus.ACTIVE,
                search != null && !search.isBlank() ? search.trim() : null,
                PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.ASC, "name"))
        ).map(mapper::toProviderProfileDto);
        return ResponseEntity.ok(CommonDtos.PaginatedResponse.from(result));
    }

    @GetMapping("/providers/{providerId}")
    public ResponseEntity<AdminDtos.AdminProviderSnapshotDto> getProvider(@PathVariable Long providerId) {
        return ResponseEntity.ok(adminService.getProviderSnapshot(providerId));
    }

    @GetMapping("/providers/{providerId}/courses")
    public ResponseEntity<List<ProviderDtos.CourseDto>> getProviderCourses(
            @PathVariable Long providerId,
            @RequestParam(required = false) CourseStatus status
    ) {
        return ResponseEntity.ok(adminService.getProviderCourses(providerId, status));
    }
}
