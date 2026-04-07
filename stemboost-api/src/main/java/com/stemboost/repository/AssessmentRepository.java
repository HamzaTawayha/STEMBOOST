package com.stemboost.repository;

import com.stemboost.model.Assessment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AssessmentRepository extends MongoRepository<Assessment, Long> {
    List<Assessment> findByLearningPathId(Long learningPathId);
    List<Assessment> findByAccessibleFormatTrue();
}
