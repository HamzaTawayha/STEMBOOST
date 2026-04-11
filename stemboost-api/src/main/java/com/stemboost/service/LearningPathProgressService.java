package com.stemboost.service;

import java.util.List;

import com.stemboost.model.LearningPathProgress;

public interface LearningPathProgressService {
    
    LearningPathProgress findByUserIdAndPathId(String userId, String pathId);
    LearningPathProgress completeModule(String progressId, String moduleId);
    LearningPathProgress uncompleteModule(String progressId, String moduleId);
    List<LearningPathProgress> findAllProgressForUser(String userId);
    void createNewLearningPathProgressForUser(String userId, String pathId, int totalModules);
}
