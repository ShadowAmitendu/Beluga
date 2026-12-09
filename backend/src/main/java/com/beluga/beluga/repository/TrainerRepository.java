package com.beluga.beluga.repository;

import com.beluga.beluga.domain.entity.Trainer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrainerRepository extends JpaRepository<Trainer, Long> {
    List<Trainer> findByProviderUserId(Long providerId);
    Optional<Trainer> findByIdAndProviderUserId(Long id, Long providerId);
}
