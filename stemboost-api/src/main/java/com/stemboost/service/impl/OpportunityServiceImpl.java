package com.stemboost.service.impl;

import com.stemboost.exceptions.EntityNotFoundException;
import com.stemboost.model.Opportunity;
import com.stemboost.repository.OpportunityRepository;
import com.stemboost.service.OpportunityService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class OpportunityServiceImpl implements OpportunityService {

    private final OpportunityRepository opportunityRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Opportunity> getAllOpportunities() {
        return opportunityRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Opportunity findById(final String id) {
        return opportunityRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(id));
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
    public Opportunity updateOpportunity(String id, Opportunity opportunityDetails) {
        Opportunity opportunity = findById(id);
        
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
    public void deleteOpportunity(String id) {
        Opportunity opportunity = findById(id);
        opportunityRepository.delete(opportunity);
    }

    @Override
    public void addRequiredSkill(String opportunityId, String skill) {
        Opportunity opportunity = findById(opportunityId);
        
        opportunity.addRequiredSkill(skill);
        opportunityRepository.save(opportunity);
    }

    @Override
    public void removeRequiredSkill(String opportunityId, String skill) {
        Opportunity opportunity = findById(opportunityId);
        
        opportunity.removeRequiredSkill(skill);
        opportunityRepository.save(opportunity);
    }
}
