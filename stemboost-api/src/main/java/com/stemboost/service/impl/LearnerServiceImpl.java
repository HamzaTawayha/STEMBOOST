package com.stemboost.service.impl;

import com.stemboost.model.Learner;
import com.stemboost.model.LearningPath;
import com.stemboost.model.Mentor;
import com.stemboost.model.Opportunity;
import com.stemboost.repository.LearnerRepository;
import com.stemboost.repository.LearningPathRepository;
import com.stemboost.repository.MentorRepository;
import com.stemboost.repository.OpportunityRepository;
import com.stemboost.service.LearnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class LearnerServiceImpl implements LearnerService {

    private final LearnerRepository learnerRepository;
    private final LearningPathRepository learningPathRepository;
    private final MentorRepository mentorRepository;
    private final OpportunityRepository opportunityRepository;

    @Autowired
    public LearnerServiceImpl(LearnerRepository learnerRepository,
                             LearningPathRepository learningPathRepository,
                             MentorRepository mentorRepository,
                             OpportunityRepository opportunityRepository) {
        this.learnerRepository = learnerRepository;
        this.learningPathRepository = learningPathRepository;
        this.mentorRepository = mentorRepository;
        this.opportunityRepository = opportunityRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Learner> getAllLearners() {
        return learnerRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Learner> getLearnerById(Long id) {
        return learnerRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Learner> getLearnerByEmail(String email) {
        return learnerRepository.findByEmail(email);
    }

    @Override
    public Learner createLearner(Learner learner) {
        if (learnerRepository.findByEmail(learner.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Learner with email " + learner.getEmail() + " already exists");
        }
        return learnerRepository.save(learner);
    }

    @Override
    public Learner updateLearner(Long id, Learner learnerDetails) {
        Learner learner = learnerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Learner not found with id: " + id));
        
        learner.setName(learnerDetails.getName());
        learner.setEmail(learnerDetails.getEmail());
        learner.setSkillLevel(learnerDetails.getSkillLevel());
        learner.setGoals(learnerDetails.getGoals());
        learner.setPreferredPacing(learnerDetails.getPreferredPacing());
        
        if (learnerDetails.getAccessibilityProfile() != null) {
            learner.setAccessibilityProfile(learnerDetails.getAccessibilityProfile());
        }
        
        return learnerRepository.save(learner);
    }

    @Override
    public void deleteLearner(Long id) {
        Learner learner = learnerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Learner not found with id: " + id));
        learnerRepository.delete(learner);
    }

    @Override
    public void enrollLearnerInPath(Long learnerId, Long pathId) {
        Learner learner = learnerRepository.findById(learnerId)
                .orElseThrow(() -> new IllegalArgumentException("Learner not found"));
        LearningPath path = learningPathRepository.findById(pathId)
                .orElseThrow(() -> new IllegalArgumentException("Learning path not found"));
        
        learner.enrollInLearningPath(pathId);
        path.addLearner(learnerId);
        
        learnerRepository.save(learner);
        learningPathRepository.save(path);
    }

    @Override
    public void unenrollLearnerFromPath(Long learnerId, Long pathId) {
        Learner learner = learnerRepository.findById(learnerId)
                .orElseThrow(() -> new IllegalArgumentException("Learner not found"));
        LearningPath path = learningPathRepository.findById(pathId)
                .orElseThrow(() -> new IllegalArgumentException("Learning path not found"));
        
        learner.unenrollFromLearningPath(pathId);
        path.removeLearner(learnerId);
        
        learnerRepository.save(learner);
        learningPathRepository.save(path);
    }

    @Override
    public void assignMentorToLearner(Long learnerId, Long mentorId) {
        Learner learner = learnerRepository.findById(learnerId)
                .orElseThrow(() -> new IllegalArgumentException("Learner not found"));
        Mentor mentor = mentorRepository.findById(mentorId)
                .orElseThrow(() -> new IllegalArgumentException("Mentor not found"));
        
        if (!mentor.canMentor()) {
            throw new IllegalStateException("Mentor cannot mentor this learner (accessibility training required)");
        }
        
        learner.assignMentor(mentorId);
        mentor.addLearner(learnerId);
        
        learnerRepository.save(learner);
        mentorRepository.save(mentor);
    }

    @Override
    public void removeMentorFromLearner(Long learnerId, Long mentorId) {
        Learner learner = learnerRepository.findById(learnerId)
                .orElseThrow(() -> new IllegalArgumentException("Learner not found"));
        Mentor mentor = mentorRepository.findById(mentorId)
                .orElseThrow(() -> new IllegalArgumentException("Mentor not found"));
        
        learner.removeMentor(mentorId);
        mentor.removeLearner(learnerId);
        
        learnerRepository.save(learner);
        mentorRepository.save(mentor);
    }

    @Override
    public void applyLearnerToOpportunity(Long learnerId, Long opportunityId) {
        Learner learner = learnerRepository.findById(learnerId)
                .orElseThrow(() -> new IllegalArgumentException("Learner not found"));
        Opportunity opportunity = opportunityRepository.findById(opportunityId)
                .orElseThrow(() -> new IllegalArgumentException("Opportunity not found"));
        
        if (!learner.isCompatibleWithOpportunity(opportunity.isAccessibilitySupported())) {
            throw new IllegalStateException("Learner requires accessibility support but opportunity does not provide it");
        }
        
        learner.applyForOpportunity(opportunityId);
        opportunity.addApplicant(learnerId);
        
        learnerRepository.save(learner);
        opportunityRepository.save(opportunity);
    }

    @Override
    public void withdrawLearnerFromOpportunity(Long learnerId, Long opportunityId) {
        Learner learner = learnerRepository.findById(learnerId)
                .orElseThrow(() -> new IllegalArgumentException("Learner not found"));
        Opportunity opportunity = opportunityRepository.findById(opportunityId)
                .orElseThrow(() -> new IllegalArgumentException("Opportunity not found"));
        
        learner.withdrawFromOpportunity(opportunityId);
        opportunity.removeApplicant(learnerId);
        
        learnerRepository.save(learner);
        opportunityRepository.save(opportunity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LearningPath> getRecommendedPaths(Long learnerId) {
        Learner learner = learnerRepository.findById(learnerId)
                .orElseThrow(() -> new IllegalArgumentException("Learner not found"));
        
        String skillLevel = learner.getSkillLevel();
        return learningPathRepository.findByDifficultyLevel(skillLevel);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Mentor> getCompatibleMentors(Long learnerId) {
        Learner learner = learnerRepository.findById(learnerId)
                .orElseThrow(() -> new IllegalArgumentException("Learner not found"));
        
        List<Mentor> allMentors = mentorRepository.findAll();
        
        if (learner.requiresAccessibilitySupport()) {
            return allMentors.stream()
                    .filter(Mentor::isTrainedInAccessibility)
                    .collect(Collectors.toList());
        }
        
        return allMentors;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Opportunity> getCompatibleOpportunities(Long learnerId) {
        Learner learner = learnerRepository.findById(learnerId)
                .orElseThrow(() -> new IllegalArgumentException("Learner not found"));
        
        List<Opportunity> allOpportunities = opportunityRepository.findAll();
        
        return allOpportunities.stream()
                .filter(opp -> learner.isCompatibleWithOpportunity(opp.isAccessibilitySupported()))
                .filter(Opportunity::isActive)
                .collect(Collectors.toList());
    }
}
