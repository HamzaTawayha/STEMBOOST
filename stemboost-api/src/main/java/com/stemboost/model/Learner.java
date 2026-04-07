package com.stemboost.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = {"id", "email"})
@ToString(of = {"id", "name", "email", "skillLevel"})
@Document(collection = "learners")
public class Learner {

    @Id
    private Long id;

    @Setter(AccessLevel.NONE)
    private String name;

    @Indexed(unique = true)
    @Setter(AccessLevel.NONE)
    private String email;

    private String skillLevel;
    private String goals;
    private String preferredPacing;
    private AccessibilityProfile accessibilityProfile;

    @Setter(AccessLevel.NONE)
    private List<Long> learningPathIds = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    private List<Long> mentorIds = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    private List<Long> opportunityIds = new ArrayList<>();

    public Learner(String name, String email, String skillLevel, String goals, String preferredPacing) {
        this.setName(name);
        this.setEmail(email);
        this.skillLevel = skillLevel;
        this.goals = goals;
        this.preferredPacing = preferredPacing;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name.trim();
    }

    public void setEmail(String email) {
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        this.email = email.toLowerCase();
    }

    public List<Long> getLearningPathIds() {
        return Collections.unmodifiableList(learningPathIds);
    }

    public List<Long> getMentorIds() {
        return Collections.unmodifiableList(mentorIds);
    }

    public List<Long> getOpportunityIds() {
        return Collections.unmodifiableList(opportunityIds);
    }

    public void enrollInLearningPath(Long learningPathId) {
        if (learningPathId == null) {
            throw new IllegalArgumentException("Learning path ID cannot be null");
        }
        if (!learningPathIds.contains(learningPathId)) {
            learningPathIds.add(learningPathId);
        }
    }

    public void unenrollFromLearningPath(Long learningPathId) {
        learningPathIds.remove(learningPathId);
    }

    public void assignMentor(final Long mentorId) {
        if (mentorId == null) {
            throw new IllegalArgumentException("Mentor ID cannot be null or empty");
        }
        if (!mentorIds.contains(mentorId)) {
            mentorIds.add(mentorId);
        }
    }

    public void removeMentor(Long mentorId) {
        mentorIds.remove(mentorId);
    }

    public void applyForOpportunity(Long opportunityId) {
        if (opportunityId == null) {
            throw new IllegalArgumentException("Opportunity ID cannot be null");
        }
        if (!opportunityIds.contains(opportunityId)) {
            opportunityIds.add(opportunityId);
        }
    }

    public void withdrawFromOpportunity(Long opportunityId) {
        opportunityIds.remove(opportunityId);
    }

    public boolean requiresAccessibilitySupport() {
        return accessibilityProfile != null && accessibilityProfile.hasAnyRequirements();
    }

    public boolean isCompatibleWithOpportunity(boolean opportunityAccessibilitySupported) {
        return !requiresAccessibilitySupport() || opportunityAccessibilitySupported;
    }
}
