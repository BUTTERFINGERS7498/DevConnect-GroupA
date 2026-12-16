package com.devconnect.DevConnect.dto.project;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;

import java.util.List;

/**
 * Partial update body for PATCH /api/v1/projects/{id}.
 *
 * Same presence-flag trick as PatchDeveloperRequestDTO:
 * omitted JSON properties stay unchanged, present ones are applied.
 * githubUrl may be sent as JSON null to clear it.
 */
public class PatchProjectRequestDTO {

    private String projectTitle;
    private String description;
    private String githubUrl;
    private Long ownerId;
    private List<String> techStack;
    private List<Long> memberIds;

    private boolean projectTitlePresent;
    private boolean descriptionPresent;
    private boolean githubUrlPresent;
    private boolean ownerIdPresent;
    private boolean techStackPresent;
    private boolean memberIdsPresent;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    @JsonSetter("projectTitle")
    public void setProjectTitle(String projectTitle) {
        this.projectTitlePresent = true;
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    @JsonSetter("description")
    public void setDescription(String description) {
        this.descriptionPresent = true;
        this.description = description;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    @JsonSetter("githubUrl")
    public void setGithubUrl(String githubUrl) {
        this.githubUrlPresent = true;
        this.githubUrl = githubUrl;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    @JsonSetter("ownerId")
    public void setOwnerId(Long ownerId) {
        this.ownerIdPresent = true;
        this.ownerId = ownerId;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    @JsonSetter("techStack")
    public void setTechStack(List<String> techStack) {
        this.techStackPresent = true;
        this.techStack = techStack;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    @JsonSetter("memberIds")
    public void setMemberIds(List<Long> memberIds) {
        this.memberIdsPresent = true;
        this.memberIds = memberIds;
    }

    @JsonIgnore
    public boolean isProjectTitlePresent() {
        return projectTitlePresent;
    }

    @JsonIgnore
    public boolean isDescriptionPresent() {
        return descriptionPresent;
    }

    @JsonIgnore
    public boolean isGithubUrlPresent() {
        return githubUrlPresent;
    }

    @JsonIgnore
    public boolean isOwnerIdPresent() {
        return ownerIdPresent;
    }

    @JsonIgnore
    public boolean isTechStackPresent() {
        return techStackPresent;
    }

    @JsonIgnore
    public boolean isMemberIdsPresent() {
        return memberIdsPresent;
    }
}
