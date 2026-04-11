package com.stemboost.controller;

import com.stemboost.model.Mentor;
import com.stemboost.service.MentorService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/mentors")
@RequiredArgsConstructor
public class MentorController {

    private final MentorService mentorService;

    @GetMapping
    public ResponseEntity<List<Mentor>> getAllMentors() {
        return ResponseEntity.ok(mentorService.getAllMentors());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Mentor> getMentorById(@PathVariable String id) {
        return ResponseEntity.ok(mentorService.findById(id));
    }

    @GetMapping("/accessibility-trained")
    public ResponseEntity<List<Mentor>> getAccessibilityTrainedMentors() {
        return ResponseEntity.ok(mentorService.getAccessibilityTrainedMentors());
    }

    @GetMapping("/available")
    public ResponseEntity<List<Mentor>> getAvailableMentors(@RequestParam(defaultValue = "5") int maxLearners) {
        return ResponseEntity.ok(mentorService.getAvailableMentors(maxLearners));
    }

    @PostMapping
    public ResponseEntity<Mentor> createMentor(@RequestBody Mentor mentor) {
        Mentor savedMentor = mentorService.createMentor(mentor);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedMentor);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Mentor> updateMentor(@RequestBody Mentor mentorDetails) {
        try {
            Mentor updatedMentor = mentorService.updateMentor(mentorDetails);
            return ResponseEntity.ok(updatedMentor);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMentor(@PathVariable String id) {
        try {
            mentorService.deleteMentor(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/specializations")
    public ResponseEntity<Void> addSpecialization(@PathVariable String id, @RequestBody String specialization) {
        try {
            mentorService.addSpecialization(id, specialization);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}/specializations/{specialization}")
    public ResponseEntity<Void> removeSpecialization(@PathVariable String id, @PathVariable String specialization) {
        try {
            mentorService.removeSpecialization(id, specialization);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
