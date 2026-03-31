package com.stemboost.service;

import com.stemboost.model.Opportunity;
import java.util.List;
import java.util.Optional;

public interface OpportunityService {
    
    List<Opportunity> getAllOpportunities();
    
    Optional<Opportunity> getOpportunityById(Long id);
    
    List<Opportunity> getAccessibleOpportunities();
    
    List<Opportunity> getActiveOpportunities();
    
    List<Opportunity> getOpportunitiesByType(Opportunity.OpportunityType type);
    
    Opportunity createOpportunity(Opportunity opportunity);
    
    Opportunity updateOpportunity(Long id, Opportunity opportunityDetails);
    
    void deleteOpportunity(Long id);
    
    void addRequiredSkill(Long opportunityId, String skill);
    
    void removeRequiredSkill(Long opportunityId, String skill);
}
