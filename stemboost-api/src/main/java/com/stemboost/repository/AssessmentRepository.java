package com.stemboost.repository;

import com.stemboost.model.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AssessmentRepository extends JpaRepository<Assessment, Long> {
    List<Assessment> findByLearningPathId(Long learningPathId);
    List<Assessment> findByAccessibleFormatTrue();
}
