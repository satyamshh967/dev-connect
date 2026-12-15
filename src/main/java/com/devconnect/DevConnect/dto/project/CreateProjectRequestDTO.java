package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

/**
 * Request body for POST /api/v1/projects.
 * projectId, createdAt and updatedAt are server-controlled and are not accepted.
 */
public class CreateProjectRequestDTO {

    @NotBlank(message = "Title is required and must not be blank")
    @Size(max = 150, message = "Title must not exceed 150 characters")
    private String title;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    // Optional on create: defaults to OPEN
    private ProjectStatus status;

    // ID of an existing developer who owns the project
    @NotNull(message = "ownerId is required")
    private Long ownerId;

    // Optional: omitted/null = no members.
    private List<@Valid ProjectMemberRequestDTO> members;

    public CreateProjectRequestDTO() {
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
