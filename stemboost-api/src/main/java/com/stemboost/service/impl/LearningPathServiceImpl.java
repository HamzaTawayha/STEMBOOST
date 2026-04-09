package com.stemboost.service.impl;

import com.stemboost.model.LearningPath;
import com.stemboost.repository.LearningPathRepository;
import com.stemboost.service.LearningPathService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class LearningPathServiceImpl implements LearningPathService {

    private final LearningPathRepository learningPathRepository;

    @Autowired
    public LearningPathServiceImpl(LearningPathRepository learningPathRepository) {
        this.learningPathRepository = learningPathRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LearningPath> getAllLearningPaths() {
        return learningPathRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LearningPath> getLearningPathById(Long id) {
        return learningPathRepository.findById(id);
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
    public LearningPath updateLearningPath(Long id, LearningPath pathDetails) {
        LearningPath path = learningPathRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Learning path not found with id: " + id));
        
        path.setTitle(pathDetails.getTitle());
        path.setDescription(pathDetails.getDescription());
        path.setDifficultyLevel(pathDetails.getDifficultyLevel());
        path.setEstimatedDurationHours(pathDetails.getEstimatedDurationHours());
        path.setCourseGoals(pathDetails.getCourseGoals());
        path.setDurationWeeks(pathDetails.getDurationWeeks());
        
        return learningPathRepository.save(path);
    }

    @Override
    public void deleteLearningPath(Long id) {
        LearningPath path = learningPathRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Learning path not found with id: " + id));
        learningPathRepository.delete(path);
    }

    @Override
    public void addSkillToPath(Long pathId, String skill) {
        LearningPath path = learningPathRepository.findById(pathId)
                .orElseThrow(() -> new IllegalArgumentException("Learning path not found"));
        
        path.addSkill(skill);
        learningPathRepository.save(path);
    }

    @Override
    public void removeSkillFromPath(Long pathId, String skill) {
        LearningPath path = learningPathRepository.findById(pathId)
                .orElseThrow(() -> new IllegalArgumentException("Learning path not found"));
        
        path.removeSkill(skill);
        learningPathRepository.save(path);
    }
}
