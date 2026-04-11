package com.stemboost.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stemboost.exceptions.EntityNotFoundException;
import com.stemboost.model.LearningPathProgress;
import com.stemboost.repository.LearningPathProgressRepository;
import com.stemboost.service.LearningPathProgressService;

import io.jsonwebtoken.lang.Collections;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class LearningPathProgressServiceImpl implements LearningPathProgressService {
    private final LearningPathProgressRepository repo;
    
    @Override
    public LearningPathProgress findByUserIdAndPathId(String userId, String pathId) {
        return repo.findByUserIdAndLearningPathId(userId, pathId).orElseGet(() -> createNewProgress(userId, pathId, 0));
    }

    @Override
    public List<LearningPathProgress> findAllProgressForUser(String userId) {
        return repo.findByUserId(userId).orElseGet(Collections::emptyList);
    }

    @Override
    public LearningPathProgress completeModule(String progressId, String moduleId) {
        LearningPathProgress pathProgress = repo.findById(progressId)
            .orElseThrow(() -> new EntityNotFoundException(progressId));
        pathProgress.completeModule(moduleId);
        pathProgress.setLastAccessedDate(LocalDateTime.now());
        repo.save(pathProgress);
        return pathProgress;
    }

    @Override
    public LearningPathProgress uncompleteModule(String progressId, String moduleId) {
        LearningPathProgress pathProgress = repo.findById(progressId)
            .orElseThrow(() -> new EntityNotFoundException(progressId));
        pathProgress.uncompleteModule(moduleId);
        pathProgress.setLastAccessedDate(LocalDateTime.now());
        repo.save(pathProgress);
        return pathProgress;
    }

    @Override
    public void createNewLearningPathProgressForUser(String userId, String pathId, int totalModules) {
        repo.save(createNewProgress(userId, pathId, totalModules));
    }

    private LearningPathProgress createNewProgress(String userId, String pathId, int totalModules) {
        LocalDateTime currentTime = LocalDateTime.now();
        LearningPathProgress progress = new LearningPathProgress();
        progress.setUserId(userId);
        progress.setLearningPathId(pathId);
        progress.setEnrollmentDate(currentTime);
        progress.setTotalModules(totalModules);
        progress.setLastAccessedDate(currentTime);

        return repo.save(progress);
    }

}
