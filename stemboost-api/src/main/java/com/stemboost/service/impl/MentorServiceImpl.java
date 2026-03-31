package com.stemboost.service.impl;

import com.stemboost.model.Mentor;
import com.stemboost.repository.MentorRepository;
import com.stemboost.service.MentorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class MentorServiceImpl implements MentorService {

    private final MentorRepository mentorRepository;

    @Autowired
    public MentorServiceImpl(MentorRepository mentorRepository) {
        this.mentorRepository = mentorRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Mentor> getAllMentors() {
        return mentorRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Mentor> getMentorById(Long id) {
        return mentorRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Mentor> getAccessibilityTrainedMentors() {
        return mentorRepository.findByTrainedInAccessibility(true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Mentor> getAvailableMentors(int maxLearnersPerMentor) {
        return mentorRepository.findAll().stream()
                .filter(mentor -> mentor.isAvailable(maxLearnersPerMentor))
                .collect(Collectors.toList());
    }

    @Override
    public Mentor createMentor(Mentor mentor) {
        return mentorRepository.save(mentor);
    }

    @Override
    public Mentor updateMentor(Long id, Mentor mentorDetails) {
        Mentor mentor = mentorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mentor not found with id: " + id));
        
        mentor.setName(mentorDetails.getName());
        mentor.setEmail(mentorDetails.getEmail());
        mentor.setExpertise(mentorDetails.getExpertise());
        mentor.setBio(mentorDetails.getBio());
        mentor.setTrainedInAccessibility(mentorDetails.isTrainedInAccessibility());
        
        return mentorRepository.save(mentor);
    }

    @Override
    public void deleteMentor(Long id) {
        Mentor mentor = mentorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mentor not found with id: " + id));
        mentorRepository.delete(mentor);
    }

    @Override
    public void addSpecialization(Long mentorId, String specialization) {
        Mentor mentor = mentorRepository.findById(mentorId)
                .orElseThrow(() -> new IllegalArgumentException("Mentor not found"));
        
        mentor.addSpecialization(specialization);
        mentorRepository.save(mentor);
    }

    @Override
    public void removeSpecialization(Long mentorId, String specialization) {
        Mentor mentor = mentorRepository.findById(mentorId)
                .orElseThrow(() -> new IllegalArgumentException("Mentor not found"));
        
        mentor.removeSpecialization(specialization);
        mentorRepository.save(mentor);
    }
}
