package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * Custom JPQL query for skill-based search against the actual relationship.
     * JPQL uses entity / property names (Project.techStack, Skill.name),
     * not table / column names.
     *
     * This query:
     *   - Selects distinct Project objects
     *   - Joins on the techStack collection
     *   - Filters where skill name matches (case insensitive)
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)")
    public List<Project> getProjectsBySkill(@Param("skillName") String skill);

    /**
     * Projects the developer owns OR is enrolled in via ProjectMember.
     * DISTINCT avoids duplicate rows when a developer is both owner and member.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId")
    public List<Project> getProjectsByDeveloperId(@Param("developerId") Long developerId);
}
