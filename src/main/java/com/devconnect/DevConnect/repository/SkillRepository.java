package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    /**
     * Derived query: SELECT * FROM skills WHERE LOWER(name) = LOWER(?)
     * Used so we reuse an existing skill row instead of inserting a duplicate name.
     */
    Optional<Skill> findByNameIgnoreCase(String name);
}
