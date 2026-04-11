package com.stemboost.service;

import com.stemboost.model.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    
    User findById(String id);
    
    Optional<User> findByEmail(String email);
    
    User updateUser(User userDetails);

    void save(User userDetails);

    List<String> getEnrolledPathIds(String userId);
    
    void deleteUser(String id);
    
    void assignMentor(String userId, String mentorId);
    
    void removeMentor(String userId, String mentorId);
    
    void applyToOpportunity(String userId, String opportunityId);
    
    void withdrawFromOpportunity(String userId, String opportunityId);
}
