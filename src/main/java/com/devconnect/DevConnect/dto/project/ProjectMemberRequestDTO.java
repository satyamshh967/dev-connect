package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.MemberRole;
import jakarta.validation.constraints.*;

/**
 * One entry of the "members" array in project create/update requests.
 * The developer is referenced by ID; role defaults to CONTRIBUTOR when omitted.
 */
public class ProjectMemberRequestDTO {

    @NotNull(message = "members[].developerId is required")
    private Long developerId;

    // OWNER, ADMIN, MENTOR or CONTRIBUTOR (default CONTRIBUTOR)
    private MemberRole role;

    public ProjectMemberRequestDTO() {
        // Default constructor required by Jackson
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public MemberRole getRole() {
        return role;
    }

    public void setRole(MemberRole role) {
        this.role = role;
    }
}
