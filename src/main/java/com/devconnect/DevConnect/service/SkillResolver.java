package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns a list of skill names from a request DTO into managed Skill entities.
 * If the name already exists we reuse that row (case-insensitive).
 * If it doesn't, we insert it with category "General".
 */
@Component
public class SkillResolver {

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolve(List<String> names) {
        if(names == null || names.isEmpty()) {
            return new ArrayList<>();
        }

        List<Skill> resolved = new ArrayList<>();
        List<String> seen = new ArrayList<>();

        for(String raw : names) {
            if(raw == null || raw.isBlank()) {
                throw new IllegalArgumentException("Skill names cannot be blank");
            }

            String name = raw.trim();
            String key = name.toLowerCase();
            if(seen.contains(key)) {
                continue;
            }
            seen.add(key);

            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name, "General")));
            resolved.add(skill);
        }

        return resolved;
    }
}
