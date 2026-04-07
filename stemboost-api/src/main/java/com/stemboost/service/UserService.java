package com.stemboost.service;

import com.stemboost.model.User;
import com.stemboost.model.LearningPath;
import com.stemboost.model.Mentor;
import com.stemboost.model.Opportunity;
import java.util.List;
import java.util.Optional;

public interface UserService {
    
    Optional<User> getUserById(String id);
    
    Optional<User> getUserByEmail(String email);
    
    User updateUser(String id, User userDetails);
    
    void deleteUser(String id);
    
    void enrollInLearningPath(String userId, Long pathId);
    
    void unenrollFromLearningPath(String userId, Long pathId);
    
    void assignMentor(String userId, Long mentorId);
    
    void removeMentor(String userId, Long mentorId);
    
    void applyToOpportunity(String userId, Long opportunityId);
    
    void withdrawFromOpportunity(String userId, Long opportunityId);
    
    List<LearningPath> getEnrolledPaths(String userId);
    
    List<LearningPath> getRecommendedPaths(String userId);
    
    List<Mentor> getCompatibleMentors(String userId);
    
    List<Opportunity> getCompatibleOpportunities(String userId);
}
