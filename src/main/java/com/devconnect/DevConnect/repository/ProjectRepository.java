package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ─── Inherited from JpaRepository: save, findById, findAll, existsById, ... ───

    // ─── Duplicate rule: one owner cannot have two projects with the same title ───

    // Derived Query : ... WHERE owner_id = ? AND LOWER(title) = LOWER(?)
    boolean existsByOwnerDeveloperIdAndTitleIgnoreCase(Long ownerId, String title);

    // Same check for updates, ignoring the project being updated
    boolean existsByOwnerDeveloperIdAndTitleIgnoreCaseAndProjectIdNot(Long ownerId, String title, Long projectId);

    /**
     * Projects a developer is involved in, through BOTH relationships of the model:
     *   - Project.owner            (projects.owner_id)
     *   - Project.members.developer (project_members.developer_id)
     *
     * LEFT JOIN so that projects without members are still found via the owner.
     * DISTINCT because the join can produce the same project once per member row.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m" +
            " WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId" +
            " ORDER BY p.projectId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);

    /**
     * Skill-based project search. In this (Group B) model a Project has no skill list of its own;
     * skills belong to developers. A project matches when its owner OR any of its members
     * has the given skill (case-insensitive name match).
     *
     * Several developers on one project can share the skill, so DISTINCT removes duplicates.
     */
    @Query("SELECT DISTINCT p FROM Project p" +
            " JOIN p.owner o" +
            " LEFT JOIN o.skills os" +
            " LEFT JOIN p.members m" +
            " LEFT JOIN m.developer md" +
            " LEFT JOIN md.skills ms" +
            " WHERE LOWER(os.name) = LOWER(:skillName) OR LOWER(ms.name) = LOWER(:skillName)" +
            " ORDER BY p.projectId")
    List<Project> findProjectsBySkill(@Param("skillName") String skillName);
}
