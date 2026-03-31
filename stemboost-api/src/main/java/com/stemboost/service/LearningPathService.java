package com.stemboost.service;

import com.stemboost.model.LearningPath;
import java.util.List;
import java.util.Optional;

public interface LearningPathService {
    
    List<LearningPath> getAllLearningPaths();
    
    Optional<LearningPath> getLearningPathById(Long id);
    
    List<LearningPath> getLearningPathsByDifficulty(String level);
    
    LearningPath createLearningPath(LearningPath learningPath);
    
    LearningPath updateLearningPath(Long id, LearningPath pathDetails);
    
    void deleteLearningPath(Long id);
    
    void addSkillToPath(Long pathId, String skill);
    
    void removeSkillFromPath(Long pathId, String skill);
}
