package com.stemboost.service.matching;

import com.stemboost.model.Learner;
import com.stemboost.model.Opportunity;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class LearnerOpportunityMatchingStrategy implements MatchingStrategy<Learner, Opportunity> {

    @Override
    public List<Opportunity> findMatches(Learner learner, List<Opportunity> candidates) {
        return candidates.stream()
                .filter(Opportunity::isActive)
                .filter(learner::isCompatibleWithOpportunity)
                .sorted(Comparator.comparingDouble((Opportunity opp) -> calculateCompatibilityScore(learner, opp)).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public double calculateCompatibilityScore(Learner learner, Opportunity opportunity) {
        double score = 0.0;
        
        if (learner.requiresAccessibilitySupport() && opportunity.isAccessibilitySupported()) {
            score += 50.0;
        }
        
        if (!learner.requiresAccessibilitySupport()) {
            score += 10.0;
        }
        
        if (opportunity.isActive()) {
            score += 30.0;
        } else if (opportunity.isUpcoming()) {
            score += 15.0;
        }
        
        if (opportunity.getAccessibilityFeatures() != null && !opportunity.getAccessibilityFeatures().isEmpty()) {
            score += 10.0;
        }
        
        return score;
    }
}
