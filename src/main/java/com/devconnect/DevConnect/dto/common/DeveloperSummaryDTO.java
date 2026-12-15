package com.devconnect.DevConnect.dto.common;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * Small, bounded view of a developer used inside other responses (e.g. a project's owner),
 * instead of embedding the full Developer entity.
 */
@JsonPropertyOrder({"id", "name", "email"})
public class DeveloperSummaryDTO {

    private Long id;

    private String name;

    private String email;

    public DeveloperSummaryDTO() {
        // Default constructor required by Jackson
    }

    public DeveloperSummaryDTO(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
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
}
