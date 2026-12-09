package com.beluga.beluga.controller;

import com.beluga.beluga.domain.entity.User;
import com.beluga.beluga.domain.enums.EnrollmentStatus;
import com.beluga.beluga.domain.enums.UserRole;
import com.beluga.beluga.dto.CommonDtos;
import com.beluga.beluga.dto.ProviderDtos;
import com.beluga.beluga.dto.StudentDtos;
import com.beluga.beluga.exception.ApiException;
import com.beluga.beluga.security.CurrentUserService;
import com.beluga.beluga.service.ProviderService;
import com.beluga.beluga.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/me")
@RequiredArgsConstructor
public class MeController {

    private final CurrentUserService currentUserService;
    private final StudentService studentService;
    private final ProviderService providerService;

    @GetMapping("/profile")
    public ResponseEntity<?> getMyProfile() {
        User user = currentUserService.requireAuthenticatedUser();
        if (user.getRole() == UserRole.STUDENT) {
            return ResponseEntity.ok(studentService.getMyProfile());
        }
        if (user.getRole() == UserRole.COURSE_PROVIDER) {
            return ResponseEntity.ok(providerService.getMyProfile());
        }
        throw ApiException.badRequest("Admin accounts do not have a student or provider profile.");
    }

    @PatchMapping("/profile")
    public ResponseEntity<StudentDtos.StudentProfileDto> updateStudentProfile(
            @Valid @RequestBody StudentDtos.UpdateStudentProfileRequest request
    ) {
        return ResponseEntity.ok(studentService.updateMyProfile(request));
    }

    @PatchMapping("/provider-profile")
    public ResponseEntity<ProviderDtos.ProviderProfileDto> updateProviderProfile(
            @Valid @RequestBody ProviderDtos.UpdateProviderProfileRequest request
    ) {
        return ResponseEntity.ok(providerService.updateMyProfile(request));
    }

    @GetMapping("/enrollments")
    public ResponseEntity<List<StudentDtos.StudentEnrollmentDto>> listMyEnrollments(
            @RequestParam(required = false) EnrollmentStatus status
    ) {
        return ResponseEntity.ok(studentService.listMyEnrollments(status));
    }

    @PatchMapping("/enrollments/{enrollmentId}/progress")
    public ResponseEntity<StudentDtos.StudentEnrollmentDto> updateProgress(
            @PathVariable Long enrollmentId,
            @Valid @RequestBody StudentDtos.ProgressUpdateRequest request
    ) {
        return ResponseEntity.ok(studentService.updateProgress(enrollmentId, request));
    }

    @PostMapping("/enrollments/{enrollmentId}/revise")
    public ResponseEntity<StudentDtos.StudentEnrollmentDto> reviseEnrollment(@PathVariable Long enrollmentId) {
        return ResponseEntity.ok(studentService.reviseEnrollment(enrollmentId));
    }

    @PostMapping("/enrollments/{enrollmentId}/rejoin-requests")
    public ResponseEntity<StudentDtos.StudentEnrollmentDto> requestRejoin(
            @PathVariable Long enrollmentId,
            @RequestBody(required = false) StudentDtos.RejoinRequestPayload payload
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.requestRejoin(enrollmentId, payload));
    }

    @GetMapping("/enrollments/{enrollmentId}/alternatives")
    public ResponseEntity<List<StudentDtos.AlternativeCourseOfferDto>> listAlternatives(@PathVariable Long enrollmentId) {
        return ResponseEntity.ok(studentService.listAlternativeCourses(enrollmentId));
    }

    @PostMapping("/enrollments/{enrollmentId}/claim-alternative")
    public ResponseEntity<StudentDtos.StudentCouponDto> claimAlternative(
            @PathVariable Long enrollmentId,
            @Valid @RequestBody StudentDtos.ClaimAlternativeRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentService.claimAlternative(enrollmentId, request.replacementCourseId()));
    }

    @GetMapping("/coupons")
    public ResponseEntity<List<StudentDtos.StudentCouponDto>> listMyCoupons() {
        return ResponseEntity.ok(studentService.listMyCoupons());
    }

    @PostMapping("/certificates/redeem-coupon")
    public ResponseEntity<StudentDtos.StudentCouponDto> redeemCoupon(
            @Valid @RequestBody StudentDtos.RedeemCouponRequest request
    ) {
        return ResponseEntity.ok(studentService.redeemCoupon(request));
    }

    @GetMapping("/roles")
    public ResponseEntity<List<CommonDtos.CareerRoleDto>> listTargetRoles() {
        return ResponseEntity.ok(studentService.listTargetRoles());
    }

    @PostMapping("/roles")
    public ResponseEntity<List<CommonDtos.CareerRoleDto>> addTargetRole(
            @Valid @RequestBody StudentDtos.AddTargetRoleRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.addTargetRole(request.roleId()));
    }

    @DeleteMapping("/roles/{roleId}")
    public ResponseEntity<Void> removeTargetRole(@PathVariable Long roleId) {
        studentService.removeTargetRole(roleId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/skills/summary")
    public ResponseEntity<StudentDtos.SkillSummaryDto> skillSummary() {
        return ResponseEntity.ok(studentService.getSkillSummary());
    }

    @GetMapping("/courses/recommendations")
    public ResponseEntity<List<ProviderDtos.CourseDto>> recommendCourses() {
        return ResponseEntity.ok(studentService.recommendCourses());
    }

    @GetMapping("/certificates")
    public ResponseEntity<List<StudentDtos.StudentCertificateDto>> listCertificates() {
        return ResponseEntity.ok(studentService.listMyCertificates());
    }

    @PostMapping("/certificates")
    public ResponseEntity<StudentDtos.StudentCertificateDto> addExternalCertificate(
            @Valid @RequestBody StudentDtos.CreateExternalCertificateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.addExternalCertificate(request));
    }

    @GetMapping("/projects")
    public ResponseEntity<List<StudentDtos.StudentProjectDto>> listProjects() {
        return ResponseEntity.ok(studentService.listMyProjects());
    }

    @PostMapping("/projects")
    public ResponseEntity<StudentDtos.StudentProjectDto> addProject(
            @Valid @RequestBody StudentDtos.CreateProjectRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.addProject(request));
    }

    @GetMapping("/resumes")
    public ResponseEntity<List<StudentDtos.StudentResumeDto>> listResumes() {
        return ResponseEntity.ok(studentService.listMyResumes());
    }

    @PostMapping("/resumes")
    public ResponseEntity<StudentDtos.StudentResumeDto> addResume(
            @Valid @RequestBody StudentDtos.CreateResumeRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.addResume(request));
    }

    // Provider-specific /me endpoints
    @GetMapping("/courses")
    public ResponseEntity<List<ProviderDtos.CourseDto>> listProviderCourses() {
        return ResponseEntity.ok(providerService.listMyCourses());
    }

    @GetMapping("/trainers")
    public ResponseEntity<List<ProviderDtos.TrainerDto>> listTrainers() {
        return ResponseEntity.ok(providerService.listMyTrainers());
    }

    @GetMapping("/trainers/{trainerId}")
    public ResponseEntity<ProviderDtos.TrainerDto> getTrainer(@PathVariable Long trainerId) {
        return ResponseEntity.ok(providerService.getMyTrainer(trainerId));
    }

    @PostMapping("/trainers")
    public ResponseEntity<ProviderDtos.TrainerDto> createTrainer(
            @Valid @RequestBody ProviderDtos.CreateTrainerRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(providerService.createTrainer(request));
    }
}
