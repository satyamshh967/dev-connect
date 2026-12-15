package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.ProjectMemberResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;

import java.util.List;

/**
 * Converts Project entities into response DTOs. The owner becomes a DeveloperSummaryDTO and
 * each ProjectMember becomes a ProjectMemberResponseDTO, so no entity graph is exposed.
 */
public final class ProjectMapper {

    private ProjectMapper() {
    }

    public static ProjectResponseDTO toResponse(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setId(project.getProjectId());
        dto.setTitle(project.getTitle());
        dto.setDescription(project.getDescription());
        dto.setStatus(project.getStatus());
        dto.setOwner(DeveloperMapper.toSummary(project.getOwner()));
        dto.setMembers(project.getMembers().stream().map(ProjectMapper::toMemberResponse).toList());
        dto.setCreatedAt(project.getCreatedAt());
        dto.setUpdatedAt(project.getUpdatedAt());
        return dto;
    }

    public static List<ProjectResponseDTO> toResponseList(List<Project> projects) {
        return projects.stream().map(ProjectMapper::toResponse).toList();
    }

    private static ProjectMemberResponseDTO toMemberResponse(ProjectMember member) {
        return new ProjectMemberResponseDTO(
                member.getDeveloper().getDeveloperId(),
                member.getDeveloper().getName(),
                member.getMemberRole(),
                member.getJoinedAt());
    }
}
