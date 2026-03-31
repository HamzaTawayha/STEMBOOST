package com.stemboost.service;

import com.stemboost.model.Mentor;
import java.util.List;
import java.util.Optional;

public interface MentorService {
    
    List<Mentor> getAllMentors();
    
    Optional<Mentor> getMentorById(Long id);
    
    List<Mentor> getAccessibilityTrainedMentors();
    
    List<Mentor> getAvailableMentors(int maxLearnersPerMentor);
    
    Mentor createMentor(Mentor mentor);
    
    Mentor updateMentor(Long id, Mentor mentorDetails);
    
    void deleteMentor(Long id);
    
    void addSpecialization(Long mentorId, String specialization);
    
    void removeSpecialization(Long mentorId, String specialization);
}
