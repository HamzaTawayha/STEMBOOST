package com.stemboost.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "opportunities")
@NoArgsConstructor
public class Opportunity {

    @Getter

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    private OpportunityType type;

    private String organization;

    private String location;

    private LocalDate startDate;

    private LocalDate endDate;

    private Boolean accessibilitySupported;

    @Column(length = 1000)
    private String accessibilityFeatures;

    @ManyToMany(mappedBy = "opportunities")
    private List<Learner> learners = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "opportunity_required_skills", joinColumns = @JoinColumn(name = "opportunity_id"))
    @Column(name = "skill")
    private List<String> requiredSkills = new ArrayList<>();

    public Opportunity(String title, String description, OpportunityType type, String organization) {
        this.setTitle(title);
        this.description = description;
        this.type = type;
        this.organization = organization;
        this.accessibilitySupported = false;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        this.title = title.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public OpportunityType getType() {
        return type;
    }

    public void setType(OpportunityType type) {
        this.type = type;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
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

    public void setAccessibilitySupported(Boolean accessibilitySupported) {
        this.accessibilitySupported = accessibilitySupported;
    }

    public String getAccessibilityFeatures() {
        return accessibilityFeatures;
    }

    public void setAccessibilityFeatures(String accessibilityFeatures) {
        this.accessibilityFeatures = accessibilityFeatures;
    }

    public List<Learner> getApplicants() {
        return Collections.unmodifiableList(learners);
    }

    public List<String> getRequiredSkills() {
        return Collections.unmodifiableList(requiredSkills);
    }

    public void addApplicant(Learner learner) {
        if (learner != null && !learners.contains(learner)) {
            learners.add(learner);
        }
    }

    public void removeApplicant(Learner learner) {
        learners.remove(learner);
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
        return learners.size();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Opportunity)) return false;
        Opportunity that = (Opportunity) o;
        return Objects.equals(id, that.id) && Objects.equals(title, that.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title);
    }

    @Override
    public String toString() {
        return "Opportunity{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", type=" + type +
                ", organization='" + organization + '\'' +
                ", accessibilitySupported=" + accessibilitySupported +
                '}';
    }

    public enum OpportunityType {
        JOB_EXPLORATION,
        INTERNSHIP,
        WORKPLACE_READINESS_TRAINING,
        WORK_BASED_LEARNING,
        POST_SECONDARY_EDUCATION
    }
}
