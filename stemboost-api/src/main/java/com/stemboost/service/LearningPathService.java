package com.stemboost.service;

import com.stemboost.model.LearningPath;
import java.util.List;

public interface LearningPathService {

    LearningPath findById(String pathId);

    boolean assertExists(String pathId);
    
    List<LearningPath> getAllLearningPaths();
        
    List<LearningPath> getLearningPathsByDifficulty(String level);
    
    LearningPath createLearningPath(LearningPath learningPath);
    
    LearningPath updateLearningPath(String id, LearningPath pathDetails);
    
    void deleteLearningPath(String id);
    
    void addSkillToPath(String pathId, String skill);
    
    void removeSkillFromPath(String pathId, String skill);
}
