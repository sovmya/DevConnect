package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Duplicate rule: same title (ignoring case) for the same owner
    boolean existsByProjectTitleIgnoreCaseAndProjectOwner_Id(String projectTitle, Long ownerId);

    boolean existsByProjectTitleIgnoreCaseAndProjectOwner_IdAndProjectIdNot(
            String projectTitle, Long ownerId, Long projectId);

    // Skill search on the project's skills (case-insensitive, no duplicate projects)
    @Query("SELECT DISTINCT p FROM Project p JOIN p.skills s WHERE LOWER(s) = LOWER(:skill)")
    List<Project> searchBySkill(@Param("skill") String skill);

    // Projects a developer owns OR is a member of (via ProjectMember), no duplicates
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m "
            + "WHERE p.projectOwner.id = :developerId OR m.developer.id = :developerId")
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}