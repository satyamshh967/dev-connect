package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.common.DeveloperSummaryDTO;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response body for a single project (also used as the element type for list responses).
 * The owner is a DeveloperSummaryDTO and members are ProjectMemberResponseDTOs,
 * so no entity graph (project -> developer -> projects -> ...) is serialized.
 */
@JsonPropertyOrder({"id", "title", "description", "status", "owner", "members", "createdAt", "updatedAt"})
public class ProjectResponseDTO {

    private Long id;

    private String title;

    private String description;

    private ProjectStatus status;

    private DeveloperSummaryDTO owner;

    private List<ProjectMemberResponseDTO> members;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public ProjectResponseDTO() {
        // Default constructor required by Jackson
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public DeveloperSummaryDTO getOwner() {
        return owner;
    }

    public void setOwner(DeveloperSummaryDTO owner) {
        this.owner = owner;
    }

    public List<ProjectMemberResponseDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberResponseDTO> members) {
        this.members = members;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
