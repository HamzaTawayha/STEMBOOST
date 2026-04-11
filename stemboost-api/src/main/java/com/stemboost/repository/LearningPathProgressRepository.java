package com.stemboost.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.stemboost.model.LearningPathProgress;
import java.util.List;



@Repository
public interface LearningPathProgressRepository extends MongoRepository<LearningPathProgress, String> {
    Optional<LearningPathProgress> findByUserIdAndLearningPathId(String userId, String learningPathId);
    Optional<List<LearningPathProgress>> findByUserId(String userId);
}
