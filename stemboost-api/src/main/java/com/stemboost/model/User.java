package com.stemboost.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@Document(collection = "users")
public class User {

    @Id
    private String id;

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Indexed(unique = true)
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    private Set<String> roles = new HashSet<>();

    private boolean enabled = true;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt = LocalDateTime.now();

    private String skillLevel;
    private String goals;
    private String preferredPacing;
    private AccessibilitySettings accessibilitySettings;
    private List<String> learningPathIds = new ArrayList<>();
    private List<String> mentorIds = new ArrayList<>();
    private List<String> opportunityIds = new ArrayList<>();

    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.roles.add("ROLE_USER");
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void addRole(String role) {
        this.roles.add(role);
    }

    public void removeRole(String role) {
        this.roles.remove(role);
    }

    public boolean hasRole(String role) {
        return this.roles.contains(role);
    }

    public boolean isLearner() {
        return this.roles.contains("ROLE_LEARNER");
    }

    public boolean isAdmin() {
        return this.roles.contains("ROLE_ADMIN");
    }

    public List<String> getLearningPathIds() {
        return learningPathIds != null ? Collections.unmodifiableList(learningPathIds) : Collections.emptyList();
    }

    public List<String> getMentorIds() {
        return mentorIds != null ? Collections.unmodifiableList(mentorIds) : Collections.emptyList();
    }

    public List<String> getOpportunityIds() {
        return opportunityIds != null ? Collections.unmodifiableList(opportunityIds) : Collections.emptyList();
    }

    public void enrollInLearningPath(String learningPathId) {
        if (learningPathId == null) {
            throw new IllegalArgumentException("Learning path ID cannot be null");
        }
        if (learningPathIds == null) {
            learningPathIds = new ArrayList<>();
        }
        if (!learningPathIds.contains(learningPathId)) {
            learningPathIds.add(learningPathId);
        }
    }

    public void unenrollFromLearningPath(String learningPathId) {
        if (learningPathIds != null) {
            learningPathIds.remove(learningPathId);
        }
    }

    public void assignMentor(String mentorId) {
        if (mentorId == null) {
            throw new IllegalArgumentException("Mentor ID cannot be null");
        }
        if (mentorIds == null) {
            mentorIds = new ArrayList<>();
        }
        if (!mentorIds.contains(mentorId)) {
            mentorIds.add(mentorId);
        }
    }

    public void removeMentor(String mentorId) {
        if (mentorIds != null) {
            mentorIds.remove(mentorId);
        }
    }

    public void applyForOpportunity(String opportunityId) {
        if (opportunityId == null) {
            throw new IllegalArgumentException("Opportunity ID cannot be null");
        }
        if (opportunityIds == null) {
            opportunityIds = new ArrayList<>();
        }
        if (!opportunityIds.contains(opportunityId)) {
            opportunityIds.add(opportunityId);
        }
    }

    public void withdrawFromOpportunity(String opportunityId) {
        if (opportunityIds != null) {
            opportunityIds.remove(opportunityId);
        }
    }

    public boolean requiresAccessibilitySupport() {
        return accessibilitySettings != null && accessibilitySettings.hasAnyRequirements();
    }

    public boolean isCompatibleWithOpportunity(boolean opportunityAccessibilitySupported) {
        return !requiresAccessibilitySupport() || opportunityAccessibilitySupported;
    }
}
