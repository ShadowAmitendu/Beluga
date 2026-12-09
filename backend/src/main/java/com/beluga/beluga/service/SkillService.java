package com.beluga.beluga.service;

import com.beluga.beluga.domain.entity.Skill;
import com.beluga.beluga.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SkillService {

    private final SkillRepository skillRepository;

    @Transactional
    public Set<Skill> resolveSkills(List<String> names) {
        Set<Skill> resolved = new LinkedHashSet<>();
        if (names == null) {
            return resolved;
        }
        for (String raw : names) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String trimmed = raw.trim();
            Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                    .orElseGet(() -> skillRepository.save(Skill.builder().name(trimmed).build()));
            resolved.add(skill);
        }
        return resolved;
    }
}
