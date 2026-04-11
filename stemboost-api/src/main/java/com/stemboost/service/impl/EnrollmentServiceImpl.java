package com.stemboost.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stemboost.model.LearningPath;
import com.stemboost.model.User;
import com.stemboost.service.EnrollmentService;
import com.stemboost.service.LearningPathProgressService;
import com.stemboost.service.LearningPathService;
import com.stemboost.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {
    private static final Logger logger = LoggerFactory.getLogger(EnrollmentServiceImpl.class);
    private final UserService userService;
    private final LearningPathService learningPathService;
    private final LearningPathProgressService learningPathProgressService;

    @Override
    public void enrollInLearningPath(String userId, String pathId) {
        LearningPath path = learningPathService.findById(pathId);
        User user = userService.findById(userId);

        if (!user.isLearner()) {
            throw new IllegalStateException("User must have ROLE_LEARNER to enroll in learning paths");
        }
        user.enrollInLearningPath(pathId);
        userService.save(user);
        logger.info("Successfully enrolled user {} in path {}", userId, pathId);
        learningPathProgressService.createNewLearningPathProgressForUser(userId, pathId, path.getTotalModules());
    }

    @Override
    public void unenrollFromLearningPath(String userId, String pathId) {
        if (!learningPathService.assertExists(pathId)) {
            throw new IllegalStateException("Learning path not found: " + pathId);
        }
        User user = userService.findById(userId);
        user.unenrollFromLearningPath(pathId);
        userService.save(user);
    }
}
