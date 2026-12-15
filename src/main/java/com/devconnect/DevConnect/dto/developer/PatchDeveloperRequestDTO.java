package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;
import java.util.List;

/**
 * Request body for PATCH /api/v1/developers/{id} (partial update).
 *
 * Null handling:
 * - A field that is omitted OR sent as explicit null is treated as "not provided":
 *   the stored value stays unchanged. (Jackson cannot tell the two apart for a plain field.)
 * - To CLEAR an optional text field (city, gitHubUrl, linkedInUrl) send an empty string "".
 * - Required fields (name, email, phoneNumber, bio, yearsOfExperience) cannot be cleared:
 *   null leaves them unchanged and a blank value is rejected with 400.
 * - skillIds: null/omitted keeps the current skills, [] removes all skills, a list replaces them.
 */
public class PatchDeveloperRequestDTO {

    @Pattern(regexp = "(?s).*\\S.*", message = "Name must not be blank when provided")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Pattern(regexp = "(?s).*\\S.*", message = "Email must not be blank when provided")
    @Email(message = "Email must be a valid email address")
    private String email;

    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Phone number must be 10-15 digits, optionally starting with +")
    private String phoneNumber;

    @Pattern(regexp = "(?s).*\\S.*", message = "Bio must not be blank when provided")
    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;

    // Optional; "" clears it
    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @DecimalMin(value = "0.0", message = "Years of experience cannot be negative")
    @DecimalMax(value = "60.0", message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    // Optional, must be unique across developers; "" clears it
    @Pattern(regexp = "^$|^(https?://)?(www\\.)?github\\.com/[A-Za-z0-9-]{1,39}/?$", message = "GitHub URL must look like https://github.com/<username>")
    private String gitHubUrl;

    // Optional, must be unique across developers; "" clears it
    @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
    private String linkedInUrl;

    // IDs of existing skills (see /api/v1/skills). null/omitted = keep current skills, [] = remove all skills.
    private List<Long> skillIds;

    public PatchDeveloperRequestDTO() {
        // Default constructor required by Jackson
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

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
    }
}
