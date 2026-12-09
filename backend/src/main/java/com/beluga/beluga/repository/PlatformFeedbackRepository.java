package com.beluga.beluga.repository;

import com.beluga.beluga.domain.entity.PlatformFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlatformFeedbackRepository extends JpaRepository<PlatformFeedback, Long> {
    List<PlatformFeedback> findAllByOrderByCreatedAtDesc();
    List<PlatformFeedback> findByUserIdOrderByCreatedAtDesc(Long userId);
}
