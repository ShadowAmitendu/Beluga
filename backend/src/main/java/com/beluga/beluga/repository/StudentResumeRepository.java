package com.beluga.beluga.repository;

import com.beluga.beluga.domain.entity.StudentResume;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentResumeRepository extends JpaRepository<StudentResume, Long> {
    List<StudentResume> findByStudentUserIdOrderByUploadedAtDesc(Long studentId);
}
