package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

/**
 * Request body for PUT /api/v1/projects/{id} (full update / replacement).
 *
 * Differs from create: status is required, and an omitted members list means
 * "no members" (the list is replaced). The ID comes from the path; createdAt never changes.
 */
public class UpdateProjectRequestDTO {

    @NotBlank(message = "Title is required and must not be blank")
    @Size(max = 150, message = "Title must not exceed 150 characters")
    private String title;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @NotNull(message = "Status is required for a full update")
    private ProjectStatus status;

    // ID of an existing developer who owns the project
    @NotNull(message = "ownerId is required")
    private Long ownerId;

    // Omitted/null/[] = project ends up with no members (full replacement).
    private List<@Valid ProjectMemberRequestDTO> members;

    public UpdateProjectRequestDTO() {
        // Default constructor required by Jackson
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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<@Valid ProjectMemberRequestDTO> getMembers() {
        return members;
    }

    public void setMembers(List<@Valid ProjectMemberRequestDTO> members) {
        this.members = members;
    }
}
