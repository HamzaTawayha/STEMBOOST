package com.stemboost.controller;

import com.stemboost.model.Mentor;
import com.stemboost.service.MentorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/mentors")
@CrossOrigin(origins = "http://localhost:4200")
public class MentorController {

    private final MentorService mentorService;

    @Autowired
    public MentorController(MentorService mentorService) {
        this.mentorService = mentorService;
    }

    @GetMapping
    public ResponseEntity<List<Mentor>> getAllMentors() {
        return ResponseEntity.ok(mentorService.getAllMentors());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Mentor> getMentorById(@PathVariable Long id) {
        return mentorService.getMentorById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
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
    public ResponseEntity<Mentor> updateMentor(@PathVariable Long id, @RequestBody Mentor mentorDetails) {
        try {
            Mentor updatedMentor = mentorService.updateMentor(id, mentorDetails);
            return ResponseEntity.ok(updatedMentor);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMentor(@PathVariable Long id) {
        try {
            mentorService.deleteMentor(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/specializations")
    public ResponseEntity<Void> addSpecialization(@PathVariable Long id, @RequestBody String specialization) {
        try {
            mentorService.addSpecialization(id, specialization);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}/specializations/{specialization}")
    public ResponseEntity<Void> removeSpecialization(@PathVariable Long id, @PathVariable String specialization) {
        try {
            mentorService.removeSpecialization(id, specialization);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
