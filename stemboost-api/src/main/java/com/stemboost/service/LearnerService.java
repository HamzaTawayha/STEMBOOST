package com.stemboost.service;

import com.stemboost.model.Learner;
import com.stemboost.model.LearningPath;
import com.stemboost.model.Mentor;
import com.stemboost.model.Opportunity;
import java.util.List;
import java.util.Optional;

public interface LearnerService {
    
    List<Learner> getAllLearners();
    
    Optional<Learner> getLearnerById(Long id);
    
    Optional<Learner> getLearnerByEmail(String email);
    
    Learner createLearner(Learner learner);
    
    Learner updateLearner(Long id, Learner learnerDetails);
    
    void deleteLearner(Long id);
    
    void enrollLearnerInPath(Long learnerId, Long pathId);
    
    void unenrollLearnerFromPath(Long learnerId, Long pathId);
    
    void assignMentorToLearner(Long learnerId, Long mentorId);
    
    void removeMentorFromLearner(Long learnerId, Long mentorId);
    
    void applyLearnerToOpportunity(Long learnerId, Long opportunityId);
    
    void withdrawLearnerFromOpportunity(Long learnerId, Long opportunityId);
    
    List<LearningPath> getRecommendedPaths(Long learnerId);
    
    List<Mentor> getCompatibleMentors(Long learnerId);
    
    List<Opportunity> getCompatibleOpportunities(Long learnerId);
}
