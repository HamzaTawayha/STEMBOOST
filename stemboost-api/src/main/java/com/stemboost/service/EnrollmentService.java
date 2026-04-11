package com.stemboost.service;

public interface EnrollmentService {
    void enrollInLearningPath(String userId, String pathId);
    void unenrollFromLearningPath(String userId, String pathId);
}
