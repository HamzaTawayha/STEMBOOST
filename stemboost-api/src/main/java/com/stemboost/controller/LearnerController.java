package com.stemboost.controller;

import com.stemboost.model.Learner;
import com.stemboost.model.LearningPath;
import com.stemboost.model.Mentor;
import com.stemboost.model.Opportunity;
import com.stemboost.service.LearnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/learners")
@CrossOrigin(origins = "http://localhost:4200")
public class LearnerController {

    private final LearnerService learnerService;

    @Autowired
    public LearnerController(LearnerService learnerService) {
        this.learnerService = learnerService;
    }

    @GetMapping
    public ResponseEntity<List<Learner>> getAllLearners() {
        return ResponseEntity.ok(learnerService.getAllLearners());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Learner> getLearnerById(@PathVariable Long id) {
        return learnerService.getLearnerById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Learner> createLearner(@RequestBody Learner learner) {
        try {
            Learner savedLearner = learnerService.createLearner(learner);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedLearner);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Learner> updateLearner(@PathVariable Long id, @RequestBody Learner learnerDetails) {
        try {
            Learner updatedLearner = learnerService.updateLearner(id, learnerDetails);
            return ResponseEntity.ok(updatedLearner);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLearner(@PathVariable Long id) {
        try {
            learnerService.deleteLearner(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{learnerId}/learning-paths/{pathId}")
    public ResponseEntity<Void> enrollInLearningPath(@PathVariable Long learnerId, @PathVariable Long pathId) {
        try {
            learnerService.enrollLearnerInPath(learnerId, pathId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{learnerId}/learning-paths/{pathId}")
    public ResponseEntity<Void> unenrollFromLearningPath(@PathVariable Long learnerId, @PathVariable Long pathId) {
        try {
            learnerService.unenrollLearnerFromPath(learnerId, pathId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{learnerId}/mentors/{mentorId}")
    public ResponseEntity<Void> assignMentor(@PathVariable Long learnerId, @PathVariable Long mentorId) {
        try {
            learnerService.assignMentorToLearner(learnerId, mentorId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{learnerId}/mentors/{mentorId}")
    public ResponseEntity<Void> removeMentor(@PathVariable Long learnerId, @PathVariable Long mentorId) {
        try {
            learnerService.removeMentorFromLearner(learnerId, mentorId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{learnerId}/opportunities/{opportunityId}")
    public ResponseEntity<Void> applyToOpportunity(@PathVariable Long learnerId, @PathVariable Long opportunityId) {
        try {
            learnerService.applyLearnerToOpportunity(learnerId, opportunityId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{learnerId}/opportunities/{opportunityId}")
    public ResponseEntity<Void> withdrawFromOpportunity(@PathVariable Long learnerId, @PathVariable Long opportunityId) {
        try {
            learnerService.withdrawLearnerFromOpportunity(learnerId, opportunityId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/recommended-paths")
    public ResponseEntity<List<LearningPath>> getRecommendedPaths(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(learnerService.getRecommendedPaths(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/compatible-mentors")
    public ResponseEntity<List<Mentor>> getCompatibleMentors(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(learnerService.getCompatibleMentors(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/compatible-opportunities")
    public ResponseEntity<List<Opportunity>> getCompatibleOpportunities(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(learnerService.getCompatibleOpportunities(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
