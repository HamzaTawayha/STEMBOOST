package com.stemboost.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = {"id", "email"})
@ToString(of = {"id", "name", "email", "expertise", "trainedInAccessibility"})
@Document(collection = "mentors")
public class Mentor {

    @Id
    private String id;

    @Setter(AccessLevel.NONE)
    private String name;

    @Indexed(unique = true)
    @Setter(AccessLevel.NONE)
    private String email;

    private String expertise;
    private String bio;
    private Boolean trainedInAccessibility;

    @Setter(AccessLevel.NONE)
    private List<Long> learnerIds = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    private List<String> specializations = new ArrayList<>();

    public Mentor(String name, String email, String expertise, Boolean trainedInAccessibility) {
        this.setName(name);
        this.setEmail(email);
        this.expertise = expertise;
        this.trainedInAccessibility = trainedInAccessibility != null && trainedInAccessibility;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name.trim();
    }

    public void setEmail(String email) {
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        this.email = email.toLowerCase();
    }

    public Boolean isTrainedInAccessibility() {
        return trainedInAccessibility != null && trainedInAccessibility;
    }

    public List<Long> getLearnerIds() {
        return Collections.unmodifiableList(learnerIds);
    }

    public List<String> getSpecializations() {
        return Collections.unmodifiableList(specializations);
    }

    public void addLearner(Long learnerId) {
        if (learnerId != null && !learnerIds.contains(learnerId)) {
            learnerIds.add(learnerId);
        }
    }

    public void removeLearner(Long learnerId) {
        learnerIds.remove(learnerId);
    }

    public void addSpecialization(String specialization) {
        if (specialization != null && !specialization.trim().isEmpty() && 
            !specializations.contains(specialization)) {
            specializations.add(specialization.trim());
        }
    }

    public void removeSpecialization(String specialization) {
        specializations.remove(specialization);
    }

    public boolean hasSpecialization(String specialization) {
        return specializations.stream()
            .anyMatch(s -> s.equalsIgnoreCase(specialization));
    }

    public boolean canMentor() {
        // no-op for now. Will review later
        return true;
    }

    public int getCurrentLearnerCount() {
        return learnerIds.size();
    }

    public boolean isAvailable(int maxLearnersPerMentor) {
        return getCurrentLearnerCount() < maxLearnersPerMentor;
    }
}
