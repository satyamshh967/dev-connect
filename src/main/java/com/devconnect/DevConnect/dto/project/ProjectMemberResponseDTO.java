package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.MemberRole;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.time.LocalDateTime;

/**
 * Bounded view of one project member: the developer's id/name plus the membership data.
 */
@JsonPropertyOrder({"developerId", "name", "role", "joinedAt"})
public class ProjectMemberResponseDTO {

    private Long developerId;

    private String name;

    private MemberRole role;

    private LocalDateTime joinedAt;

    public ProjectMemberResponseDTO() {
        // Default constructor required by Jackson
    }

    public ProjectMemberResponseDTO(Long developerId, String name, MemberRole role, LocalDateTime joinedAt) {
        this.developerId = developerId;
        this.name = name;
        this.role = role;
        this.joinedAt = joinedAt;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public MemberRole getRole() {
        return role;
    }

    public void setRole(MemberRole role) {
        this.role = role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
