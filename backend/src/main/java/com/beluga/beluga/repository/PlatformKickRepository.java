package com.beluga.beluga.repository;

import com.beluga.beluga.domain.entity.PlatformKick;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlatformKickRepository extends JpaRepository<PlatformKick, Long> {
    Optional<PlatformKick> findTopByTargetUserIdAndRestoredAtIsNullOrderByKickedAtDesc(Long targetUserId);
    List<PlatformKick> findByRestoredAtIsNullOrderByKickedAtDesc();
}
