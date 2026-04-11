package com.stemboost.service;

import com.stemboost.model.Mentor;
import java.util.List;

public interface MentorService {
    
    List<Mentor> getAllMentors();
    
    Mentor findById(String id);
    
    List<Mentor> getAccessibilityTrainedMentors();
    
    List<Mentor> getAvailableMentors(int maxLearnersPerMentor);
    
    Mentor createMentor(Mentor mentor);
    
    Mentor updateMentor(Mentor mentorDetails);
    
    void deleteMentor(String id);
    
    void addSpecialization(String mentorId, String specialization);
    
    void removeSpecialization(String mentorId, String specialization);
}
