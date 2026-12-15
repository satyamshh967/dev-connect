package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

/**
 * Request body for PATCH /api/v1/projects/{id} (partial update).
 *
 * Null handling: a field that is omitted OR sent as explicit null is left unchanged.
 * members: null/omitted keeps the current members, [] removes all members,
 * a non-empty list replaces the members.
 */
public class PatchProjectRequestDTO {

    @Pattern(regexp = "(?s).*\\S.*", message = "Title must not be blank when provided")
    @Size(max = 150, message = "Title must not exceed 150 characters")
    private String title;

    @Pattern(regexp = "(?s).*\\S.*", message = "Description must not be blank when provided")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    private ProjectStatus status;

    // ID of an existing developer who owns the project
    private Long ownerId;

    // null/omitted = keep current members, [] = remove all members, a list = replace members.
    private List<@Valid ProjectMemberRequestDTO> members;

    public PatchProjectRequestDTO() {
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
