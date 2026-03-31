package com.stemboost.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "learning_paths")
@NoArgsConstructor
public class LearningPath {

    @Getter

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    private String difficultyLevel;

    private Integer estimatedDurationHours;

    @ManyToMany(mappedBy = "learningPaths")
    private List<Learner> learners = new ArrayList<>();

    @OneToMany(mappedBy = "learningPath", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Assessment> assessments = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "learning_path_skills", joinColumns = @JoinColumn(name = "learning_path_id"))
    @Column(name = "skill")
    private List<String> skills = new ArrayList<>();

    public LearningPath(String title, String description, String difficultyLevel, Integer estimatedDurationHours) {
        this.setTitle(title);
        this.description = description;
        this.difficultyLevel = difficultyLevel;
        this.estimatedDurationHours = estimatedDurationHours;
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

    public String getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(String difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }

    public Integer getEstimatedDurationHours() {
        return estimatedDurationHours;
    }

    public void setEstimatedDurationHours(Integer estimatedDurationHours) {
        if (estimatedDurationHours != null && estimatedDurationHours < 0) {
            throw new IllegalArgumentException("Duration cannot be negative");
        }
        this.estimatedDurationHours = estimatedDurationHours;
    }

    public List<Learner> getLearners() {
        return Collections.unmodifiableList(learners);
    }

    public List<Assessment> getAssessments() {
        return Collections.unmodifiableList(assessments);
    }

    public List<String> getSkills() {
        return Collections.unmodifiableList(skills);
    }

    public void addLearner(Learner learner) {
        if (learner != null && !learners.contains(learner)) {
            learners.add(learner);
        }
    }

    public void removeLearner(Learner learner) {
        learners.remove(learner);
    }

    public void addAssessment(Assessment assessment) {
        if (assessment == null) {
            throw new IllegalArgumentException("Assessment cannot be null");
        }
        if (!assessments.contains(assessment)) {
            assessments.add(assessment);
            assessment.setLearningPath(this);
        }
    }

    public void removeAssessment(Assessment assessment) {
        if (assessments.remove(assessment)) {
            assessment.setLearningPath(null);
        }
    }

    public void addSkill(String skill) {
        if (skill != null && !skill.trim().isEmpty() && !skills.contains(skill)) {
            skills.add(skill.trim());
        }
    }

    public void removeSkill(String skill) {
        skills.remove(skill);
    }

    public boolean hasSkill(String skill) {
        return skills.stream().anyMatch(s -> s.equalsIgnoreCase(skill));
    }

    public int getEnrollmentCount() {
        return learners.size();
    }

    public boolean isAdvanced() {
        return "ADVANCED".equalsIgnoreCase(difficultyLevel);
    }

    public boolean isBeginner() {
        return "BEGINNER".equalsIgnoreCase(difficultyLevel);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LearningPath)) return false;
        LearningPath that = (LearningPath) o;
        return Objects.equals(id, that.id) && Objects.equals(title, that.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title);
    }

    @Override
    public String toString() {
        return "LearningPath{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", difficultyLevel='" + difficultyLevel + '\'' +
                ", enrollmentCount=" + getEnrollmentCount() +
                '}';
    }
}
