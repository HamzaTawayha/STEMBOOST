package com.stemboost.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = {"id", "userId", "learningPathId"})
@ToString(of = {"id", "userId", "learningPathId", "completedModules", "totalModules"})
@Document(collection = "learning_path_progress")
public class LearningPathProgress {

    @Id
    private String id;

    private String userId;

    private Long learningPathId;

    @Setter(AccessLevel.NONE)
    private List<String> completedModuleIds = new ArrayList<>();

    private Integer totalModules;

    private LocalDateTime enrollmentDate;

    private LocalDateTime lastAccessedDate;

    private LocalDateTime completionDate;

    private Double overallScore;

    public LearningPathProgress(String userId, Long learningPathId, Integer totalModules) {
        this.userId = userId;
        this.learningPathId = learningPathId;
        this.totalModules = totalModules;
        this.enrollmentDate = LocalDateTime.now();
        this.lastAccessedDate = LocalDateTime.now();
    }

    public List<String> getCompletedModuleIds() {
        return Collections.unmodifiableList(completedModuleIds);
    }

    public void completeModule(String moduleId) {
        if (moduleId != null && !completedModuleIds.contains(moduleId)) {
            completedModuleIds.add(moduleId);
            this.lastAccessedDate = LocalDateTime.now();
            
            if (completedModuleIds.size() == totalModules) {
                this.completionDate = LocalDateTime.now();
            }
        }
    }

    public void uncompleteModule(String moduleId) {
        completedModuleIds.remove(moduleId);
        this.completionDate = null;
        this.lastAccessedDate = LocalDateTime.now();
    }

    public int getCompletedModulesCount() {
        return completedModuleIds.size();
    }

    public double getProgressPercentage() {
        if (totalModules == null || totalModules == 0) {
            return 0.0;
        }
        return (completedModuleIds.size() * 100.0) / totalModules;
    }

    public boolean isCompleted() {
        return completionDate != null && completedModuleIds.size() == totalModules;
    }

    public boolean isModuleCompleted(String moduleId) {
        return completedModuleIds.contains(moduleId);
    }

    public void updateLastAccessed() {
        this.lastAccessedDate = LocalDateTime.now();
    }
}
