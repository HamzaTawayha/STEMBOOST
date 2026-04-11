package com.stemboost.repository;

import com.stemboost.model.Opportunity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OpportunityRepository extends MongoRepository<Opportunity, String> {
    List<Opportunity> findByAccessibilitySupportedTrue();
    List<Opportunity> findByType(Opportunity.OpportunityType type);
}
