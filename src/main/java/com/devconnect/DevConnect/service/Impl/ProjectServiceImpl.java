package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    // ─── Reads ───────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return ProjectMapper.toResponseList(projectRepository.findAll(Sort.by("projectId")));
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        return ProjectMapper.toResponse(findProjectOrThrow(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return ProjectMapper.toResponseList(projectRepository.findProjectsBySkill(skill.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        // Unknown developer -> 404; known developer without projects -> empty list
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id " + developerId);
        }
        return ProjectMapper.toResponseList(projectRepository.findProjectsByDeveloperId(developerId));
    }

    // ─── Create ──────────────────────────────────────────────────────

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        Developer owner = findDeveloperOrThrow(requestDTO.getOwnerId());
        String title = requestDTO.getTitle().trim();

        if (projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCase(owner.getDeveloperId(), title)) {
            throw new DuplicateResourceException(
                    "Developer " + owner.getDeveloperId() + " already owns a project titled '" + title + "'");
        }

        Project project = new Project();
        project.setTitle(title);
        project.setDescription(requestDTO.getDescription().trim());
        project.setStatus(requestDTO.getStatus() != null ? requestDTO.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);
        syncMembers(project, requestDTO.getMembers());
        // projectId, createdAt, updatedAt are server-controlled

        // saveAndFlush: members' joinedAt is set by @PrePersist during the flush
        return ProjectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    // ─── Full update (PUT) ───────────────────────────────────────────

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        Project project = findProjectOrThrow(projectId);
        Developer owner = findDeveloperOrThrow(requestDTO.getOwnerId());
        String title = requestDTO.getTitle().trim();

        checkTitleNotTaken(owner.getDeveloperId(), title, projectId);

        project.setTitle(title);
        project.setDescription(requestDTO.getDescription().trim());
        project.setStatus(requestDTO.getStatus());
        project.setOwner(owner);
        if (syncMembers(project, requestDTO.getMembers())) { // null -> no members (full replacement)
            project.markUpdated();
        }

        return ProjectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    // ─── Partial update (PATCH) ──────────────────────────────────────

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        Project project = findProjectOrThrow(projectId);

        // null (omitted or explicit null) = unchanged
        Developer owner = requestDTO.getOwnerId() != null
                ? findDeveloperOrThrow(requestDTO.getOwnerId())
                : project.getOwner();
        String title = requestDTO.getTitle() != null ? requestDTO.getTitle().trim() : project.getTitle();

        // The duplicate rule depends on (owner, title), so re-check if either changes
        if (requestDTO.getOwnerId() != null || requestDTO.getTitle() != null) {
            checkTitleNotTaken(owner.getDeveloperId(), title, projectId);
        }

        project.setOwner(owner);
        project.setTitle(title);
        if (requestDTO.getDescription() != null) {
            project.setDescription(requestDTO.getDescription().trim());
        }
        if (requestDTO.getStatus() != null) {
            project.setStatus(requestDTO.getStatus());
        }
        if (requestDTO.getMembers() != null) {
            if (syncMembers(project, requestDTO.getMembers())) { // [] removes all members
                project.markUpdated();
            }
        }

        return ProjectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    // ─── Helpers ─────────────────────────────────────────────────────

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id " + projectId));
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id " + developerId));
    }

    private void checkTitleNotTaken(Long ownerId, String title, Long projectId) {
        if (projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCaseAndProjectIdNot(ownerId, title, projectId)) {
            throw new DuplicateResourceException(
                    "Developer " + ownerId + " already owns another project titled '" + title + "'");
        }
    }

    /**
     * Makes project.members match the requested list.
     *
     * Members are matched by developerId: existing rows are kept (only the role is updated),
     * missing ones are removed (orphanRemoval deletes the row) and new ones are added.
     * Keeping existing rows avoids a delete+insert of the same (project, developer) pair,
     * which would hit the unique constraint on project_members.
     *
     * @return true if any member was added, removed or had its role changed
     */
    private boolean syncMembers(Project project, List<ProjectMemberRequestDTO> requested) {
        Map<Long, MemberRole> wanted = new LinkedHashMap<>();
        if (requested != null) {
            for (ProjectMemberRequestDTO entry : requested) {
                if (entry == null || entry.getDeveloperId() == null) {
                    throw new InvalidRequestException("Each member needs a developerId");
                }
                MemberRole role = entry.getRole() != null ? entry.getRole() : MemberRole.CONTRIBUTOR;
                if (wanted.put(entry.getDeveloperId(), role) != null) {
                    throw new InvalidRequestException(
                            "Developer " + entry.getDeveloperId() + " is listed more than once in members");
                }
            }
        }

        // Resolve all developer IDs in one query; any unknown ID -> 404
        Map<Long, Developer> developers = developerRepository.findAllById(wanted.keySet()).stream()
                .collect(Collectors.toMap(Developer::getDeveloperId, Function.identity()));
        List<Long> missing = wanted.keySet().stream().filter(id -> !developers.containsKey(id)).toList();
        if (!missing.isEmpty()) {
            throw new ResourceNotFoundException("Developer(s) not found with id " + missing);
        }

        // Remove members that are no longer wanted (mutate the list; never replace it, for orphanRemoval)
        boolean changed = project.getMembers().removeIf(m -> !wanted.containsKey(m.getDeveloper().getDeveloperId()));

        // Update roles of members we keep
        Map<Long, ProjectMember> existing = project.getMembers().stream()
                .collect(Collectors.toMap(m -> m.getDeveloper().getDeveloperId(), Function.identity()));

        for (Map.Entry<Long, MemberRole> entry : wanted.entrySet()) {
            ProjectMember member = existing.get(entry.getKey());
            if (member == null) {
                member = new ProjectMember();
                member.setProject(project);
                member.setDeveloper(developers.get(entry.getKey()));
                project.getMembers().add(member);
                changed = true;
            } else if (member.getMemberRole() != entry.getValue()) {
                changed = true;
            }
            member.setMemberRole(entry.getValue());
        }
        return changed;
    }
}
