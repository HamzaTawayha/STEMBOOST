package com.stemboost.service.impl;

import com.stemboost.model.User;
import com.stemboost.exceptions.EntityNotFoundException;
import com.stemboost.model.Mentor;
import com.stemboost.model.Opportunity;
import com.stemboost.repository.UserRepository;
import com.stemboost.service.MentorService;
import com.stemboost.service.OpportunityService;
import com.stemboost.service.UserService;

import io.jsonwebtoken.lang.Collections;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final MentorService mentorService;
    private final OpportunityService opportunityService;

    @Override
    @Transactional(readOnly = true)
    public User findById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public User updateUser(User userDetails) {
        User originalUser = findById(userDetails.getId());
        if (userDetails.getAccessibilitySettings() != null) {
            originalUser.setAccessibilitySettings(userDetails.getAccessibilitySettings());
        }
        if (userDetails.getName() != null) {
            originalUser.setName(userDetails.getName());
        }
        if (userDetails.getEmail() != null) {
            originalUser.setEmail(userDetails.getEmail());
        }
        if (userDetails.getGoals() != null) {
            originalUser.setGoals(userDetails.getGoals());
        }
        originalUser.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(originalUser);
    }

    @Override
    public void save(User user) {
        userRepository.save(user);
    }

    @Override
    public void deleteUser(String id) {
        User user = findById(id);
        userRepository.delete(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getEnrolledPathIds(String userId) {
        return userRepository.findById(userId)
                .map(User::getLearningPathIds)
                .orElseGet(Collections::emptyList);
    }

    @Override
    public void assignMentor(String userId, String mentorId) {
        User user = findById(userId);
        Mentor mentor = mentorService.findById(mentorId);

        if (!user.isLearner()) {
            throw new IllegalStateException("User must have ROLE_LEARNER to be assigned a mentor");
        }

        if (!mentor.canMentor()) {
            throw new IllegalStateException("Mentor cannot mentor this user (accessibility training required)");
        }

        user.assignMentor(mentorId);
        mentor.addLearner(Long.parseLong(userId));

        userRepository.save(user);
        mentorService.updateMentor(mentor);
    }

    @Override
    public void removeMentor(String userId, String mentorId) {
        User user = findById(userId);
        Mentor mentor = mentorService.findById(mentorId);

        user.removeMentor(mentorId);
        mentor.removeLearner(Long.parseLong(userId));

        userRepository.save(user);
        mentorService.updateMentor(mentor);
    }

    @Override
    public void applyToOpportunity(String userId, String opportunityId) {
        User user = findById(userId);
        Opportunity opportunity = opportunityService.findById(opportunityId);

        if (!user.isLearner()) {
            throw new IllegalStateException("User must have ROLE_LEARNER to apply to opportunities");
        }

        if (!user.isCompatibleWithOpportunity(opportunity.isAccessibilitySupported())) {
            throw new IllegalStateException("User requires accessibility support but opportunity does not provide it");
        }

        user.applyForOpportunity(opportunityId);

        userRepository.save(user);
    }

    @Override
    public void withdrawFromOpportunity(String userId, String opportunityId) {
        User user = findById(userId);
        user.withdrawFromOpportunity(opportunityId);

        userRepository.save(user);
    }
}
