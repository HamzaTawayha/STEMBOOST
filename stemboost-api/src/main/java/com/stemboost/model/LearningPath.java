package com.stemboost.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = {"id", "title"})
@ToString(of = {"id", "title", "difficultyLevel", "estimatedDurationHours"})
@Document(collection = "learning_paths")
public class LearningPath {

    @Id
    private Long id;

    @Setter(AccessLevel.NONE)
    private String title;

    private String description;
    private String difficultyLevel;

    @Setter(AccessLevel.NONE)
    private Integer estimatedDurationHours;

    @Setter(AccessLevel.NONE)
    private List<String> learnerIds = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    private List<String> assessmentIds = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    private List<String> skills = new ArrayList<>();

    public LearningPath(String title, String description, String difficultyLevel, Integer estimatedDurationHours) {
        this.setTitle(title);
        this.description = description;
        this.difficultyLevel = difficultyLevel;
        this.setEstimatedDurationHours(estimatedDurationHours);
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        this.title = title.trim();
    }

    public void setEstimatedDurationHours(Integer estimatedDurationHours) {
        if (estimatedDurationHours != null && estimatedDurationHours < 0) {
            throw new IllegalArgumentException("Duration cannot be negative");
        }
        this.estimatedDurationHours = estimatedDurationHours;
    }

    public List<String> getLearnerIds() {
        return Collections.unmodifiableList(learnerIds);
    }

    public List<Long> getAssessmentIds() {
        return Collections.unmodifiableList(assessmentIds);
    }

    public List<String> getSkills() {
        return Collections.unmodifiableList(skills);
    }

    public void addLearner(String learnerId) {
        if (learnerId != null && !learnerIds.contains(learnerId)) {
            learnerIds.add(learnerId);
        }
    }

    public void removeLearner(String learnerId) {
        learnerIds.remove(learnerId);
    }

    public void addAssessment(Long assessmentId) {
        if (assessmentId == null) {
            throw new IllegalArgumentException("Assessment ID cannot be null");
        }
        if (!assessmentIds.contains(assessmentId)) {
            assessmentIds.add(assessmentId);
        }
    }

    public void removeAssessment(Long assessmentId) {
        assessmentIds.remove(assessmentId);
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
        return learnerIds.size();
    }

    public boolean isAdvanced() {
        return "ADVANCED".equalsIgnoreCase(difficultyLevel);
    }

    public boolean isBeginner() {
        return "BEGINNER".equalsIgnoreCase(difficultyLevel);
    }
}
