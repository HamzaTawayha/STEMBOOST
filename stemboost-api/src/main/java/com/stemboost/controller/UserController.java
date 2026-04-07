package com.stemboost.controller;

import com.stemboost.model.User;
import com.stemboost.model.LearningPath;
import com.stemboost.model.Mentor;
import com.stemboost.model.Opportunity;
import com.stemboost.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable String id) {
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable String id, @RequestBody User userDetails) {
        try {
            User updatedUser = userService.updateUser(id, userDetails);
            return ResponseEntity.ok(updatedUser);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{userId}/learning-paths/{pathId}")
    public ResponseEntity<Void> enrollInLearningPath(@PathVariable String userId, @PathVariable Long pathId) {
        try {
            userService.enrollInLearningPath(userId, pathId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{userId}/learning-paths/{pathId}")
    public ResponseEntity<Void> unenrollFromLearningPath(@PathVariable String userId, @PathVariable Long pathId) {
        try {
            userService.unenrollFromLearningPath(userId, pathId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{userId}/mentors/{mentorId}")
    public ResponseEntity<Void> assignMentor(@PathVariable String userId, @PathVariable Long mentorId) {
        try {
            userService.assignMentor(userId, mentorId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{userId}/mentors/{mentorId}")
    public ResponseEntity<Void> removeMentor(@PathVariable String userId, @PathVariable Long mentorId) {
        try {
            userService.removeMentor(userId, mentorId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{userId}/opportunities/{opportunityId}")
    public ResponseEntity<Void> applyToOpportunity(@PathVariable String userId, @PathVariable Long opportunityId) {
        try {
            userService.applyToOpportunity(userId, opportunityId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{userId}/opportunities/{opportunityId}")
    public ResponseEntity<Void> withdrawFromOpportunity(@PathVariable String userId, @PathVariable Long opportunityId) {
        try {
            userService.withdrawFromOpportunity(userId, opportunityId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/enrolled-paths")
    public ResponseEntity<List<LearningPath>> getEnrolledPaths(@PathVariable String id) {
        try {
            return ResponseEntity.ok(userService.getEnrolledPaths(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/recommended-paths")
    public ResponseEntity<List<LearningPath>> getRecommendedPaths(@PathVariable String id) {
        try {
            return ResponseEntity.ok(userService.getRecommendedPaths(id));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}/compatible-mentors")
    public ResponseEntity<List<Mentor>> getCompatibleMentors(@PathVariable String id) {
        try {
            return ResponseEntity.ok(userService.getCompatibleMentors(id));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}/compatible-opportunities")
    public ResponseEntity<List<Opportunity>> getCompatibleOpportunities(@PathVariable String id) {
        try {
            return ResponseEntity.ok(userService.getCompatibleOpportunities(id));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
