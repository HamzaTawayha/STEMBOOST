package com.stemboost.service.impl;

import com.stemboost.model.User;
import com.stemboost.model.LearningPath;
import com.stemboost.model.Mentor;
import com.stemboost.model.Opportunity;
import com.stemboost.repository.UserRepository;
import com.stemboost.repository.LearningPathRepository;
import com.stemboost.repository.MentorRepository;
import com.stemboost.repository.OpportunityRepository;
import com.stemboost.service.UserService;
import com.stemboost.service.matching.LearnerMentorMatchingStrategy;
import com.stemboost.service.matching.LearnerOpportunityMatchingStrategy;
import com.stemboost.service.matching.LearnerPathMatchingStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final LearningPathRepository learningPathRepository;
    private final MentorRepository mentorRepository;
    private final OpportunityRepository opportunityRepository;
    private final LearnerPathMatchingStrategy pathMatchingStrategy;
    private final LearnerMentorMatchingStrategy mentorMatchingStrategy;
    private final LearnerOpportunityMatchingStrategy opportunityMatchingStrategy;

    @Autowired
    public UserServiceImpl(UserRepository userRepository,
                          LearningPathRepository learningPathRepository,
                          MentorRepository mentorRepository,
                          OpportunityRepository opportunityRepository,
                          LearnerPathMatchingStrategy pathMatchingStrategy,
                          LearnerMentorMatchingStrategy mentorMatchingStrategy,
                          LearnerOpportunityMatchingStrategy opportunityMatchingStrategy) {
        this.userRepository = userRepository;
        this.learningPathRepository = learningPathRepository;
        this.mentorRepository = mentorRepository;
        this.opportunityRepository = opportunityRepository;
        this.pathMatchingStrategy = pathMatchingStrategy;
        this.mentorMatchingStrategy = mentorMatchingStrategy;
        this.opportunityMatchingStrategy = opportunityMatchingStrategy;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getUserById(String id) {
        return userRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public User updateUser(String id, User userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));
        
        user.setName(userDetails.getName());
        user.setSkillLevel(userDetails.getSkillLevel());
        user.setGoals(userDetails.getGoals());
        user.setPreferredPacing(userDetails.getPreferredPacing());
        
        if (userDetails.getAccessibilityProfile() != null) {
            user.setAccessibilityProfile(userDetails.getAccessibilityProfile());
        }
        
        user.setUpdatedAt(LocalDateTime.now());
        
        return userRepository.save(user);
    }

    @Override
    public void deleteUser(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));
        userRepository.delete(user);
    }

    @Override
    public void enrollInLearningPath(String userId, Long pathId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        LearningPath path = learningPathRepository.findById(pathId)
                .orElseThrow(() -> new IllegalArgumentException("Learning path not found"));
        
        if (!user.isLearner()) {
            throw new IllegalStateException("User must have ROLE_LEARNER to enroll in learning paths");
        }
        
        user.enrollInLearningPath(pathId);
        path.addLearner(Long.parseLong(userId));
        
        userRepository.save(user);
        learningPathRepository.save(path);
    }

    @Override
    public void unenrollFromLearningPath(String userId, Long pathId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        LearningPath path = learningPathRepository.findById(pathId)
                .orElseThrow(() -> new IllegalArgumentException("Learning path not found"));
        
        user.unenrollFromLearningPath(pathId);
        path.removeLearner(Long.parseLong(userId));
        
        userRepository.save(user);
        learningPathRepository.save(path);
    }

    @Override
    public void assignMentor(String userId, Long mentorId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Mentor mentor = mentorRepository.findById(mentorId)
                .orElseThrow(() -> new IllegalArgumentException("Mentor not found"));
        
        if (!user.isLearner()) {
            throw new IllegalStateException("User must have ROLE_LEARNER to be assigned a mentor");
        }
        
        if (!mentor.canMentor()) {
            throw new IllegalStateException("Mentor cannot mentor this user (accessibility training required)");
        }
        
        user.assignMentor(mentorId);
        mentor.addLearner(Long.parseLong(userId));
        
        userRepository.save(user);
        mentorRepository.save(mentor);
    }

    @Override
    public void removeMentor(String userId, Long mentorId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Mentor mentor = mentorRepository.findById(mentorId)
                .orElseThrow(() -> new IllegalArgumentException("Mentor not found"));
        
        user.removeMentor(mentorId);
        mentor.removeLearner(Long.parseLong(userId));
        
        userRepository.save(user);
        mentorRepository.save(mentor);
    }

    @Override
    public void applyToOpportunity(String userId, Long opportunityId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Opportunity opportunity = opportunityRepository.findById(opportunityId)
                .orElseThrow(() -> new IllegalArgumentException("Opportunity not found"));
        
        if (!user.isLearner()) {
            throw new IllegalStateException("User must have ROLE_LEARNER to apply to opportunities");
        }
        
        if (!user.isCompatibleWithOpportunity(opportunity.isAccessibilitySupported())) {
            throw new IllegalStateException("User requires accessibility support but opportunity does not provide it");
        }
        
        user.applyForOpportunity(opportunityId);
        opportunity.addApplicant(Long.parseLong(userId));
        
        userRepository.save(user);
        opportunityRepository.save(opportunity);
    }

    @Override
    public void withdrawFromOpportunity(String userId, Long opportunityId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Opportunity opportunity = opportunityRepository.findById(opportunityId)
                .orElseThrow(() -> new IllegalArgumentException("Opportunity not found"));
        
        user.withdrawFromOpportunity(opportunityId);
        opportunity.removeApplicant(Long.parseLong(userId));
        
        userRepository.save(user);
        opportunityRepository.save(opportunity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LearningPath> getEnrolledPaths(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        return user.getLearningPathIds().stream()
                .map(learningPathRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LearningPath> getRecommendedPaths(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        if (!user.isLearner()) {
            throw new IllegalStateException("User must have ROLE_LEARNER to get recommended paths");
        }
        
        List<LearningPath> allPaths = learningPathRepository.findAll();
        return pathMatchingStrategy.findMatches(user, allPaths);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Mentor> getCompatibleMentors(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        if (!user.isLearner()) {
            throw new IllegalStateException("User must have ROLE_LEARNER to get compatible mentors");
        }
        
        List<Mentor> allMentors = mentorRepository.findAll();
        return mentorMatchingStrategy.findMatches(user, allMentors);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Opportunity> getCompatibleOpportunities(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        if (!user.isLearner()) {
            throw new IllegalStateException("User must have ROLE_LEARNER to get compatible opportunities");
        }
        
        List<Opportunity> allOpportunities = opportunityRepository.findAll();
        return opportunityMatchingStrategy.findMatches(user, allOpportunities);
    }
}
