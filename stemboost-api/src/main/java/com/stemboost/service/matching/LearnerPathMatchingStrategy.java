package com.stemboost.service.matching;

import com.stemboost.model.Learner;
import com.stemboost.model.LearningPath;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class LearnerPathMatchingStrategy implements MatchingStrategy<Learner, LearningPath> {

    @Override
    public List<LearningPath> findMatches(Learner learner, List<LearningPath> candidates) {
        return candidates.stream()
                .sorted(Comparator.comparingDouble((LearningPath path) -> calculateCompatibilityScore(learner, path)).reversed())
                .limit(10)
                .collect(Collectors.toList());
    }

    @Override
    public double calculateCompatibilityScore(Learner learner, LearningPath path) {
        double score = 0.0;
        
        if (learner.getSkillLevel() != null && learner.getSkillLevel().equalsIgnoreCase(path.getDifficultyLevel())) {
            score += 50.0;
        }
        
        if (learner.getSkillLevel() != null) {
            if (learner.getSkillLevel().equalsIgnoreCase("BEGINNER") && path.isBeginner()) {
                score += 30.0;
            } else if (learner.getSkillLevel().equalsIgnoreCase("INTERMEDIATE") && !path.isBeginner() && !path.isAdvanced()) {
                score += 30.0;
            } else if (learner.getSkillLevel().equalsIgnoreCase("ADVANCED") && path.isAdvanced()) {
                score += 30.0;
            }
        }
        
        int enrollmentCount = path.getEnrollmentCount();
        if (enrollmentCount < 10) {
            score += 20.0;
        } else if (enrollmentCount < 50) {
            score += 10.0;
        }
        
        if (path.getEstimatedDurationHours() != null) {
            if (path.getEstimatedDurationHours() <= 20) {
                score += 5.0;
            }
        }
        
        return score;
    }
}
