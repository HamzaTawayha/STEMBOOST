package com.stemboost.repository;

import com.stemboost.model.Mentor;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MentorRepository extends MongoRepository<Mentor, String> {
    List<Mentor> findByTrainedInAccessibility(Boolean trained);
}
