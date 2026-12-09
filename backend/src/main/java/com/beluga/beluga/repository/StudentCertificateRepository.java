package com.beluga.beluga.repository;

import com.beluga.beluga.domain.entity.StudentCertificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentCertificateRepository extends JpaRepository<StudentCertificate, Long> {
    List<StudentCertificate> findByStudentUserIdOrderByIssuedAtDesc(Long studentId);
    Optional<StudentCertificate> findByStudentUserIdAndCourseId(Long studentId, Long courseId);
}
