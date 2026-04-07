package com.stemboost.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = {"id", "title"})
@ToString(of = {"id", "title", "type", "organization", "accessibilitySupported"})
@Document(collection = "opportunities")
public class Opportunity {

    @Id
    private Long id;

    @Setter(AccessLevel.NONE)
    private String title;

    private String description;
    private OpportunityType type;
    private String organization;
    private String location;
    private LocalDate startDate;

    @Setter(AccessLevel.NONE)
    private LocalDate endDate;

    private Boolean accessibilitySupported;
    private String accessibilityFeatures;

    @Setter(AccessLevel.NONE)
    private List<Long> applicantIds = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    private List<String> requiredSkills = new ArrayList<>();

    public Opportunity(String title, String description, OpportunityType type, String organization) {
        this.setTitle(title);
        this.description = description;
        this.type = type;
        this.organization = organization;
        this.accessibilitySupported = false;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        this.title = title.trim();
    }

    public void setEndDate(LocalDate endDate) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        this.endDate = endDate;
    }

    public Boolean isAccessibilitySupported() {
        return accessibilitySupported != null && accessibilitySupported;
    }

    public List<Long> getApplicantIds() {
        return Collections.unmodifiableList(applicantIds);
    }

    public List<String> getRequiredSkills() {
        return Collections.unmodifiableList(requiredSkills);
    }

    public void addApplicant(Long learnerId) {
        if (learnerId != null && !applicantIds.contains(learnerId)) {
            applicantIds.add(learnerId);
        }
    }

    public void removeApplicant(Long learnerId) {
        applicantIds.remove(learnerId);
    }

    public void addRequiredSkill(String skill) {
        if (skill != null && !skill.trim().isEmpty() && !requiredSkills.contains(skill)) {
            requiredSkills.add(skill.trim());
        }
    }

    public void removeRequiredSkill(String skill) {
        requiredSkills.remove(skill);
    }

    public boolean requiresSkill(String skill) {
        return requiredSkills.stream().anyMatch(s -> s.equalsIgnoreCase(skill));
    }

    public boolean isActive() {
        LocalDate today = LocalDate.now();
        if (startDate != null && today.isBefore(startDate)) {
            return false;
        }
        if (endDate != null && today.isAfter(endDate)) {
            return false;
        }
        return true;
    }

    public boolean isUpcoming() {
        return startDate != null && LocalDate.now().isBefore(startDate);
    }

    public boolean isExpired() {
        return endDate != null && LocalDate.now().isAfter(endDate);
    }

    public int getApplicantCount() {
        return applicantIds.size();
    }

    public enum OpportunityType {
        JOB_EXPLORATION,
        INTERNSHIP,
        WORKPLACE_READINESS_TRAINING,
        WORK_BASED_LEARNING,
        POST_SECONDARY_EDUCATION
    }
}
