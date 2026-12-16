package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;

import java.util.List;

/**
 * Partial update body for PATCH /api/v1/developers/{id}.
 *
 * Jackson only calls a setter if that property is present in the JSON.
 * We flip a *Present flag in each setter so the service can tell:
 *   - field omitted  → leave the stored value alone
 *   - field present  → apply it (including explicit JSON null, where allowed)
 *
 * Explicit null is allowed for githubUrl / linkedInUrl (clears the URL).
 * Explicit null on name/email/phone/bio/yearsOfExperience/skills is rejected.
 */
public class PatchDeveloperRequestDTO {

    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String githubUrl;
    private String linkedInUrl;
    private Double yearsOfExperience;
    private List<String> skills;

    private boolean namePresent;
    private boolean emailPresent;
    private boolean phoneNumberPresent;
    private boolean bioPresent;
    private boolean githubUrlPresent;
    private boolean linkedInUrlPresent;
    private boolean yearsOfExperiencePresent;
    private boolean skillsPresent;

    public PatchDeveloperRequestDTO() {}

    public String getName() {
        return name;
    }

    @JsonSetter("name")
    public void setName(String name) {
        this.namePresent = true;
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    @JsonSetter("email")
    public void setEmail(String email) {
        this.emailPresent = true;
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    @JsonSetter("phoneNumber")
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumberPresent = true;
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    @JsonSetter("bio")
    public void setBio(String bio) {
        this.bioPresent = true;
        this.bio = bio;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    @JsonSetter("githubUrl")
    public void setGithubUrl(String githubUrl) {
        this.githubUrlPresent = true;
        this.githubUrl = githubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    @JsonSetter("linkedInUrl")
    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrlPresent = true;
        this.linkedInUrl = linkedInUrl;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    @JsonSetter("yearsOfExperience")
    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperiencePresent = true;
        this.yearsOfExperience = yearsOfExperience;
    }

    public List<String> getSkills() {
        return skills;
    }

    @JsonSetter("skills")
    public void setSkills(List<String> skills) {
        this.skillsPresent = true;
        this.skills = skills;
    }

    @JsonIgnore
    public boolean isNamePresent() {
        return namePresent;
    }

    @JsonIgnore
    public boolean isEmailPresent() {
        return emailPresent;
    }

    @JsonIgnore
    public boolean isPhoneNumberPresent() {
        return phoneNumberPresent;
    }

    @JsonIgnore
    public boolean isBioPresent() {
        return bioPresent;
    }

    @JsonIgnore
    public boolean isGithubUrlPresent() {
        return githubUrlPresent;
    }

    @JsonIgnore
    public boolean isLinkedInUrlPresent() {
        return linkedInUrlPresent;
    }

    @JsonIgnore
    public boolean isYearsOfExperiencePresent() {
        return yearsOfExperiencePresent;
    }

    @JsonIgnore
    public boolean isSkillsPresent() {
        return skillsPresent;
    }
}
