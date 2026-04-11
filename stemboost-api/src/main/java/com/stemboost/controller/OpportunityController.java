package com.stemboost.controller;

import com.stemboost.model.Opportunity;
import com.stemboost.service.OpportunityService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/opportunities")
@RequiredArgsConstructor
public class OpportunityController {

    private final OpportunityService opportunityService;

    @GetMapping
    public ResponseEntity<List<Opportunity>> getAllOpportunities() {
        return ResponseEntity.ok(opportunityService.getAllOpportunities());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Opportunity> getOpportunityById(@PathVariable String id) {
        return ResponseEntity.ok(opportunityService.findById(id));
    }

    @GetMapping("/accessible")
    public ResponseEntity<List<Opportunity>> getAccessibleOpportunities() {
        return ResponseEntity.ok(opportunityService.getAccessibleOpportunities());
    }

    @GetMapping("/active")
    public ResponseEntity<List<Opportunity>> getActiveOpportunities() {
        return ResponseEntity.ok(opportunityService.getActiveOpportunities());
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Opportunity>> getOpportunitiesByType(@PathVariable Opportunity.OpportunityType type) {
        return ResponseEntity.ok(opportunityService.getOpportunitiesByType(type));
    }

    @PostMapping
    public ResponseEntity<Opportunity> createOpportunity(@RequestBody Opportunity opportunity) {
        Opportunity savedOpportunity = opportunityService.createOpportunity(opportunity);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedOpportunity);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Opportunity> updateOpportunity(@PathVariable String id, @RequestBody Opportunity opportunityDetails) {
        try {
            Opportunity updatedOpportunity = opportunityService.updateOpportunity(id, opportunityDetails);
            return ResponseEntity.ok(updatedOpportunity);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOpportunity(@PathVariable String id) {
        try {
            opportunityService.deleteOpportunity(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/skills")
    public ResponseEntity<Void> addRequiredSkill(@PathVariable String id, @RequestBody String skill) {
        try {
            opportunityService.addRequiredSkill(id, skill);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}/skills/{skill}")
    public ResponseEntity<Void> removeRequiredSkill(@PathVariable String id, @PathVariable String skill) {
        try {
            opportunityService.removeRequiredSkill(id, skill);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
