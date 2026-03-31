package com.stemboost.service.matching;

import com.stemboost.model.Learner;
import com.stemboost.model.Mentor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class LearnerMentorMatchingStrategy implements MatchingStrategy<Learner, Mentor> {

    private static final int MAX_LEARNERS_PER_MENTOR = 5;

    @Override
    public List<Mentor> findMatches(Learner learner, List<Mentor> candidates) {
        return candidates.stream()
                .filter(mentor -> mentor.canMentor(learner))
                .filter(mentor -> mentor.isAvailable(MAX_LEARNERS_PER_MENTOR))
                .sorted(Comparator.comparingDouble((Mentor mentor) -> calculateCompatibilityScore(learner, mentor)).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public double calculateCompatibilityScore(Learner learner, Mentor mentor) {
        double score = 0.0;
        
        if (learner.requiresAccessibilitySupport() && mentor.isTrainedInAccessibility()) {
            score += 50.0;
        }
        
        if (!learner.requiresAccessibilitySupport() && mentor.isTrainedInAccessibility()) {
            score += 10.0;
        }
        
        int availableCapacity = MAX_LEARNERS_PER_MENTOR - mentor.getCurrentLearnerCount();
        score += (availableCapacity * 5.0);
        
        score += mentor.getSpecializations().size() * 3.0;
        
        return score;
    }
}
