package com.stemboost.controller;

import com.stemboost.model.User;
import com.stemboost.service.EnrollmentService;
import com.stemboost.service.UserService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final EnrollmentService enrollmentService;

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable String id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    @PutMapping()
    public ResponseEntity<User> updateProfile(@RequestBody User userDetails) {
        return ResponseEntity.ok(userService.updateUser(userDetails));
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
    public ResponseEntity<Void> enrollInLearningPath(@PathVariable String userId, @PathVariable String pathId) {
        try {
            enrollmentService.enrollInLearningPath(userId, pathId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{userId}/learning-paths/{pathId}")
    public ResponseEntity<Void> unenrollFromLearningPath(@PathVariable String userId, @PathVariable String pathId) {
        try {
            enrollmentService.unenrollFromLearningPath(userId, pathId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{userId}/mentors/{mentorId}")
    public ResponseEntity<Void> assignMentor(@PathVariable String userId, @PathVariable String mentorId) {
        try {
            userService.assignMentor(userId, mentorId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{userId}/mentors/{mentorId}")
    public ResponseEntity<Void> removeMentor(@PathVariable String userId, @PathVariable String mentorId) {
        try {
            userService.removeMentor(userId, mentorId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{userId}/opportunities/{opportunityId}")
    public ResponseEntity<Void> applyToOpportunity(@PathVariable String userId, @PathVariable String opportunityId) {
        try {
            userService.applyToOpportunity(userId, opportunityId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{userId}/opportunities/{opportunityId}")
    public ResponseEntity<Void> withdrawFromOpportunity(@PathVariable String userId, @PathVariable String opportunityId) {
        try {
            userService.withdrawFromOpportunity(userId, opportunityId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/enrolled-paths")
    public ResponseEntity<List<String>> getEnrolledPaths(@PathVariable String id) {
        return ResponseEntity.ok(userService.getEnrolledPathIds(id));
    }

    @GetMapping("/{id}/recommended-paths")
    public ResponseEntity<String> getRecommendedPaths(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }

    @GetMapping("/{id}/compatible-mentors")
    public ResponseEntity<String> getCompatibleMentors(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }

    @GetMapping("/{id}/compatible-opportunities")
    public ResponseEntity<String> getCompatibleOpportunities(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }
}
