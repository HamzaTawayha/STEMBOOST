package com.stemboost.controller;

import com.stemboost.model.LearningPath;
import com.stemboost.service.LearningPathService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/learning-paths")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
public class LearningPathController {

    private static final Logger logger = LoggerFactory.getLogger(LearningPathController.class);
    private final LearningPathService learningPathService;

    @Autowired
    public LearningPathController(LearningPathService learningPathService) {
        this.learningPathService = learningPathService;
    }

    @GetMapping()
    @PreAuthorize("hasRole('ROLE_LEARNER') or hasRole('ADMIN')")
    public ResponseEntity<List<LearningPath>> getAllLearningPaths() {
        List<LearningPath> learningPaths = learningPathService.getAllLearningPaths();
        logger.info("getAllLearningPaths: found the following learning paths: {}", learningPaths);
        return ResponseEntity.ok(learningPaths);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LearningPath> getLearningPathById(@PathVariable Long id) {
        return learningPathService.getLearningPathById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/difficulty/{level}")
    public ResponseEntity<List<LearningPath>> getLearningPathsByDifficulty(@PathVariable String level) {
        return ResponseEntity.ok(learningPathService.getLearningPathsByDifficulty(level));
    }

    @PostMapping
    public ResponseEntity<LearningPath> createLearningPath(@RequestBody LearningPath learningPath) {
        LearningPath savedPath = learningPathService.createLearningPath(learningPath);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedPath);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LearningPath> updateLearningPath(@PathVariable Long id,
            @RequestBody LearningPath pathDetails) {
        try {
            LearningPath updatedPath = learningPathService.updateLearningPath(id, pathDetails);
            return ResponseEntity.ok(updatedPath);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLearningPath(@PathVariable Long id) {
        try {
            learningPathService.deleteLearningPath(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/skills")
    public ResponseEntity<Void> addSkill(@PathVariable Long id, @RequestBody String skill) {
        try {
            learningPathService.addSkillToPath(id, skill);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}/skills/{skill}")
    public ResponseEntity<Void> removeSkill(@PathVariable Long id, @PathVariable String skill) {
        try {
            learningPathService.removeSkillFromPath(id, skill);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
