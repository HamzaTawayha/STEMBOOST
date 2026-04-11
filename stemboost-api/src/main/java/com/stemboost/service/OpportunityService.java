package com.stemboost.service;

import com.stemboost.model.Opportunity;
import java.util.List;

public interface OpportunityService {
    
    List<Opportunity> getAllOpportunities();
    
    Opportunity findById(String id);
    
    List<Opportunity> getAccessibleOpportunities();
    
    List<Opportunity> getActiveOpportunities();
    
    List<Opportunity> getOpportunitiesByType(Opportunity.OpportunityType type);
    
    Opportunity createOpportunity(Opportunity opportunity);
    
    Opportunity updateOpportunity(String id, Opportunity opportunityDetails);
    
    void deleteOpportunity(String id);
    
    void addRequiredSkill(String opportunityId, String skill);
    
    void removeRequiredSkill(String opportunityId, String skill);
}
