package com.stemboost.repository;

import com.stemboost.model.Learner;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface LearnerRepository extends MongoRepository<Learner, Long> {
    Optional<Learner> findByEmail(String email);
}
