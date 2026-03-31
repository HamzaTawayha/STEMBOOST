package com.stemboost.service.matching;

import java.util.List;

public interface MatchingStrategy<T, U> {
    
    List<U> findMatches(T entity, List<U> candidates);
    
    double calculateCompatibilityScore(T entity, U candidate);
}
