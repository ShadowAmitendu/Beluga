package com.beluga.beluga.repository;

import com.beluga.beluga.domain.entity.StudentProject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentProjectRepository extends JpaRepository<StudentProject, Long> {
    List<StudentProject> findByStudentUserIdOrderByCreatedAtDesc(Long studentId);
}
