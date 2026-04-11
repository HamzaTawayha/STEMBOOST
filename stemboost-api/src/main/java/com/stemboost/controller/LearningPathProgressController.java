package com.stemboost.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stemboost.model.LearningPathProgress;
import com.stemboost.service.LearningPathProgressService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/learning-path-progress")
@RequiredArgsConstructor
public class LearningPathProgressController {
    private final LearningPathProgressService progressService;

    
    @GetMapping("/user/{userId}/path/{pathId}")
    public ResponseEntity<LearningPathProgress> getProgressByUserAndPath(
            @PathVariable String userId,
            @PathVariable String pathId
    ) {
        LearningPathProgress progress = progressService.findByUserIdAndPathId(userId, pathId);

        return ResponseEntity.ok(progress);
    }

    @PostMapping("/progress/{progressId}/module/{moduleId}/complete")
    public ResponseEntity<LearningPathProgress> completeModule(
            @PathVariable String progressId,
            @PathVariable String moduleId
    ) {
        LearningPathProgress updatedProgress =
                progressService.completeModule(progressId, moduleId);

        return ResponseEntity.ok(updatedProgress);
    }

    @PostMapping("/progress/{progressId}/module/{moduleId}/uncomplete")
    public ResponseEntity<LearningPathProgress> unCompleteModule(
            @PathVariable String progressId,
            @PathVariable String moduleId
    ) {
        LearningPathProgress updatedProgress =
                progressService.uncompleteModule(progressId, moduleId);

        return ResponseEntity.ok(updatedProgress);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<LearningPathProgress>> getAllProgressForUser(@PathVariable String userId) {
        return ResponseEntity.ok(progressService.findAllProgressForUser(userId));
    }

}
