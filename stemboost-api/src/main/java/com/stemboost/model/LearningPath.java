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
    private List<String> assessmentIds = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    private List<String> skills = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    private List<Module> modules = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    private List<String> prerequisites = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    private List<String> learningOutcomes = new ArrayList<>();

    private String courseGoals;

    private Integer durationWeeks;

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

    public List<String> getAssessmentIds() {
        return Collections.unmodifiableList(assessmentIds);
    }

    public List<String> getSkills() {
        return Collections.unmodifiableList(skills);
    }

    public void addAssessment(String assessmentId) {
        if (assessmentId == null) {
            throw new IllegalArgumentException("Assessment ID cannot be null");
        }
        if (!assessmentIds.contains(assessmentId)) {
            assessmentIds.add(assessmentId);
        }
    }

    public void removeAssessment(String assessmentId) {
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

    public boolean isAdvanced() {
        return "ADVANCED".equalsIgnoreCase(difficultyLevel);
    }

    public boolean isBeginner() {
        return "BEGINNER".equalsIgnoreCase(difficultyLevel);
    }

    public boolean isIntermediate() {
        return "INTERMEDIATE".equalsIgnoreCase(difficultyLevel);
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public void addModule(Module module) {
        if (module == null) {
            throw new IllegalArgumentException("Module cannot be null");
        }
        if (!modules.contains(module)) {
            modules.add(module);
        }
    }

    public void removeModule(Module module) {
        modules.remove(module);
    }

    public Module getModuleById(String moduleId) {
        return modules.stream()
                .filter(m -> m.getId().equals(moduleId))
                .findFirst()
                .orElse(null);
    }

    public int getTotalModules() {
        return modules.size();
    }

    public List<String> getPrerequisites() {
        return Collections.unmodifiableList(prerequisites);
    }

    public void addPrerequisite(String prerequisite) {
        if (prerequisite != null && !prerequisite.trim().isEmpty() && !prerequisites.contains(prerequisite)) {
            prerequisites.add(prerequisite.trim());
        }
    }

    public void removePrerequisite(String prerequisite) {
        prerequisites.remove(prerequisite);
    }

    public List<String> getLearningOutcomes() {
        return Collections.unmodifiableList(learningOutcomes);
    }

    public void addLearningOutcome(String outcome) {
        if (outcome != null && !outcome.trim().isEmpty() && !learningOutcomes.contains(outcome)) {
            learningOutcomes.add(outcome.trim());
        }
    }

    public void removeLearningOutcome(String outcome) {
        learningOutcomes.remove(outcome);
    }
}
