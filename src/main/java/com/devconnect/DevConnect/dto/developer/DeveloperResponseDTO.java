package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response body for a single developer (also used as the element type for list/search responses).
 *
 * Skills are returned as bounded summaries (id, name, category) instead of Skill entities,
 * so there is no recursive developer -> skill -> developers graph in the JSON.
 * Projects are NOT embedded; use GET /api/v1/projects/developers/{id} to fetch them.
 */
@JsonPropertyOrder({"id", "name", "email", "phoneNumber", "bio", "city", "yearsOfExperience", "gitHubUrl", "linkedInUrl", "skills", "createdAt", "updatedAt"})
public class DeveloperResponseDTO {

    private Long id;

    private String name;

    private String email;

    private String phoneNumber;

    private String bio;

    private String city;

    private Double yearsOfExperience;

    private String gitHubUrl;

    private String linkedInUrl;

    private List<SkillResponseDTO> skills;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public DeveloperResponseDTO() {
        // Default constructor required by Jackson
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public List<SkillResponseDTO> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillResponseDTO> skills) {
        this.skills = skills;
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
