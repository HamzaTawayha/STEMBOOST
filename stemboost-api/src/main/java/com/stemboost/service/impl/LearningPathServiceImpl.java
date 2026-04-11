package com.stemboost.service.impl;

import com.stemboost.exceptions.EntityNotFoundException;
import com.stemboost.model.LearningPath;
import com.stemboost.repository.LearningPathRepository;
import com.stemboost.service.LearningPathService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class LearningPathServiceImpl implements LearningPathService {

    private final LearningPathRepository learningPathRepository;

    @Override
    @Transactional(readOnly = true)
    public LearningPath findById(String pathId) {
        return learningPathRepository.findById(pathId)
                .orElseThrow(() -> new EntityNotFoundException(pathId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LearningPath> getAllLearningPaths() {
        return learningPathRepository.findAll();
    }

    @Override
    public boolean assertExists(String pathId) {
        return learningPathRepository.existsById(pathId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LearningPath> getLearningPathsByDifficulty(String level) {
        return learningPathRepository.findByDifficultyLevel(level);
    }

    @Override
    public LearningPath createLearningPath(LearningPath learningPath) {
        return learningPathRepository.save(learningPath);
    }

    @Override
    public LearningPath updateLearningPath(String id, LearningPath pathDetails) {
        LearningPath path = findById(id);

        BeanUtils.copyProperties(pathDetails, path, "id");

        return learningPathRepository.save(path);
    }

    @Override
    public void deleteLearningPath(String id) {
        LearningPath path = findById(id);
        learningPathRepository.delete(path);
    }

    @Override
    public void addSkillToPath(String pathId, String skill) {
        LearningPath path = findById(pathId);

        path.addSkill(skill);
        learningPathRepository.save(path);
    }

    @Override
    public void removeSkillFromPath(String pathId, String skill) {
        LearningPath path = findById(pathId);

        path.removeSkill(skill);
        learningPathRepository.save(path);
    }
}
