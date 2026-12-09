package com.beluga.beluga.repository;

import com.beluga.beluga.domain.entity.Enrollment;
import com.beluga.beluga.domain.enums.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByStudentUserId(Long studentId);
    List<Enrollment> findByStudentUserIdAndStatus(Long studentId, EnrollmentStatus status);
    Optional<Enrollment> findByStudentUserIdAndCourseId(Long studentId, Long courseId);
    Optional<Enrollment> findByIdAndStudentUserId(Long id, Long studentId);
    List<Enrollment> findByCourseId(Long courseId);
    boolean existsByStudentUserIdAndCourseProviderUserId(Long studentId, Long providerId);
    long countByCourseId(Long courseId);
}
