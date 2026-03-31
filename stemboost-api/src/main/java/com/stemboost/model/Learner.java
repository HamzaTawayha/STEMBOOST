package com.stemboost.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "learners")
@NoArgsConstructor
public class Learner {

    @Getter

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private String skillLevel;

    private String goals;

    private String preferredPacing;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "accessibility_profile_id")
    private AccessibilityProfile accessibilityProfile;

    @ManyToMany
    @JoinTable(
        name = "learner_learning_paths",
        joinColumns = @JoinColumn(name = "learner_id"),
        inverseJoinColumns = @JoinColumn(name = "learning_path_id")
    )
    private List<LearningPath> learningPaths = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = "learner_mentors",
        joinColumns = @JoinColumn(name = "learner_id"),
        inverseJoinColumns = @JoinColumn(name = "mentor_id")
    )
    private List<Mentor> mentors = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = "learner_opportunities",
        joinColumns = @JoinColumn(name = "learner_id"),
        inverseJoinColumns = @JoinColumn(name = "opportunity_id")
    )
    private List<Opportunity> opportunities = new ArrayList<>();

    public Learner(String name, String email, String skillLevel, String goals, String preferredPacing) {
        this.setName(name);
        this.setEmail(email);
        this.skillLevel = skillLevel;
        this.goals = goals;
        this.preferredPacing = preferredPacing;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        this.email = email.toLowerCase();
    }

    public String getSkillLevel() {
        return skillLevel;
    }

    public void setSkillLevel(String skillLevel) {
        this.skillLevel = skillLevel;
    }

    public String getGoals() {
        return goals;
    }

    public void setGoals(String goals) {
        this.goals = goals;
    }

    public String getPreferredPacing() {
        return preferredPacing;
    }

    public void setPreferredPacing(String preferredPacing) {
        this.preferredPacing = preferredPacing;
    }

    public AccessibilityProfile getAccessibilityProfile() {
        return accessibilityProfile;
    }

    public void setAccessibilityProfile(AccessibilityProfile accessibilityProfile) {
        this.accessibilityProfile = accessibilityProfile;
    }

    public List<LearningPath> getLearningPaths() {
        return Collections.unmodifiableList(learningPaths);
    }

    public List<Mentor> getMentors() {
        return Collections.unmodifiableList(mentors);
    }

    public List<Opportunity> getOpportunities() {
        return Collections.unmodifiableList(opportunities);
    }

    public void enrollInLearningPath(LearningPath learningPath) {
        if (learningPath == null) {
            throw new IllegalArgumentException("Learning path cannot be null");
        }
        if (!learningPaths.contains(learningPath)) {
            learningPaths.add(learningPath);
            learningPath.addLearner(this);
        }
    }

    public void unenrollFromLearningPath(LearningPath learningPath) {
        if (learningPath != null && learningPaths.contains(learningPath)) {
            learningPaths.remove(learningPath);
            learningPath.removeLearner(this);
        }
    }

    public void assignMentor(Mentor mentor) {
        if (mentor == null) {
            throw new IllegalArgumentException("Mentor cannot be null");
        }
        if (!mentors.contains(mentor)) {
            mentors.add(mentor);
            mentor.addLearner(this);
        }
    }

    public void removeMentor(Mentor mentor) {
        if (mentor != null && mentors.contains(mentor)) {
            mentors.remove(mentor);
            mentor.removeLearner(this);
        }
    }

    public void applyForOpportunity(Opportunity opportunity) {
        if (opportunity == null) {
            throw new IllegalArgumentException("Opportunity cannot be null");
        }
        if (!opportunities.contains(opportunity)) {
            opportunities.add(opportunity);
            opportunity.addApplicant(this);
        }
    }

    public void withdrawFromOpportunity(Opportunity opportunity) {
        if (opportunity != null && opportunities.contains(opportunity)) {
            opportunities.remove(opportunity);
            opportunity.removeApplicant(this);
        }
    }

    public boolean requiresAccessibilitySupport() {
        return accessibilityProfile != null && accessibilityProfile.hasAnyRequirements();
    }

    public boolean isCompatibleWithOpportunity(Opportunity opportunity) {
        if (requiresAccessibilitySupport() && !opportunity.isAccessibilitySupported()) {
            return false;
        }
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Learner)) return false;
        Learner learner = (Learner) o;
        return Objects.equals(id, learner.id) && Objects.equals(email, learner.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email);
    }

    @Override
    public String toString() {
        return "Learner{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", skillLevel='" + skillLevel + '\'' +
                '}';
    }
}
