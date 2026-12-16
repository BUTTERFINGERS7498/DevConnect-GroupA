package com.devconnect.DevConnect.dto.project;

/**
 * Bounded summary of a project member — ids + role, not the full Developer entity.
 * Returning the entity graph here would recurse (Developer → projects → members → ...).
 */
public class MemberSummaryDTO {

    private Long developerId;
    private String name;
    private String role;

    public MemberSummaryDTO() {}

    public MemberSummaryDTO(Long developerId, String name, String role) {
        this.developerId = developerId;
        this.name = name;
        this.role = role;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
