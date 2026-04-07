package com.stemboost.service.impl;

import com.stemboost.model.Opportunity;
import com.stemboost.repository.OpportunityRepository;
import com.stemboost.service.OpportunityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class OpportunityServiceImpl implements OpportunityService {

    private final OpportunityRepository opportunityRepository;

    @Autowired
    public OpportunityServiceImpl(OpportunityRepository opportunityRepository) {
        this.opportunityRepository = opportunityRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Opportunity> getAllOpportunities() {
        return opportunityRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Opportunity> getOpportunityById(final Long id) {
        return opportunityRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Opportunity> getAccessibleOpportunities() {
        return opportunityRepository.findByAccessibilitySupportedTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Opportunity> getActiveOpportunities() {
        return opportunityRepository.findAll().stream()
                .filter(Opportunity::isActive)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Opportunity> getOpportunitiesByType(Opportunity.OpportunityType type) {
        return opportunityRepository.findByType(type);
    }

    @Override
    public Opportunity createOpportunity(Opportunity opportunity) {
        return opportunityRepository.save(opportunity);
    }

    @Override
    public Opportunity updateOpportunity(Long id, Opportunity opportunityDetails) {
        Opportunity opportunity = opportunityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Opportunity not found with id: " + id));
        
        opportunity.setTitle(opportunityDetails.getTitle());
        opportunity.setDescription(opportunityDetails.getDescription());
        opportunity.setType(opportunityDetails.getType());
        opportunity.setOrganization(opportunityDetails.getOrganization());
        opportunity.setLocation(opportunityDetails.getLocation());
        opportunity.setStartDate(opportunityDetails.getStartDate());
        opportunity.setEndDate(opportunityDetails.getEndDate());
        opportunity.setAccessibilitySupported(opportunityDetails.isAccessibilitySupported());
        opportunity.setAccessibilityFeatures(opportunityDetails.getAccessibilityFeatures());
        
        return opportunityRepository.save(opportunity);
    }

    @Override
    public void deleteOpportunity(Long id) {
        Opportunity opportunity = opportunityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Opportunity not found with id: " + id));
        opportunityRepository.delete(opportunity);
    }

    @Override
    public void addRequiredSkill(Long opportunityId, String skill) {
        Opportunity opportunity = opportunityRepository.findById(opportunityId)
                .orElseThrow(() -> new IllegalArgumentException("Opportunity not found"));
        
        opportunity.addRequiredSkill(skill);
        opportunityRepository.save(opportunity);
    }

    @Override
    public void removeRequiredSkill(Long opportunityId, String skill) {
        Opportunity opportunity = opportunityRepository.findById(opportunityId)
                .orElseThrow(() -> new IllegalArgumentException("Opportunity not found"));
        
        opportunity.removeRequiredSkill(skill);
        opportunityRepository.save(opportunity);
    }
}
