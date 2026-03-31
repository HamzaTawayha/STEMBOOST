package com.stemboost.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "mentors")
@NoArgsConstructor
public class Mentor {

    @Getter

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private String expertise;

    private String bio;

    private Boolean trainedInAccessibility;

    @ManyToMany(mappedBy = "mentors")
    private List<Learner> learners = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "mentor_specializations", joinColumns = @JoinColumn(name = "mentor_id"))
    @Column(name = "specialization")
    private List<String> specializations = new ArrayList<>();

    public Mentor(String name, String email, String expertise, Boolean trainedInAccessibility) {
        this.setName(name);
        this.setEmail(email);
        this.expertise = expertise;
        this.trainedInAccessibility = trainedInAccessibility != null && trainedInAccessibility;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        this.email = email.toLowerCase();
    }

    public String getExpertise() {
        return expertise;
    }

    public void setExpertise(String expertise) {
        this.expertise = expertise;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Boolean isTrainedInAccessibility() {
        return trainedInAccessibility != null && trainedInAccessibility;
    }

    public void setTrainedInAccessibility(Boolean trainedInAccessibility) {
        this.trainedInAccessibility = trainedInAccessibility;
    }

    public List<Learner> getLearners() {
        return Collections.unmodifiableList(learners);
    }

    public List<String> getSpecializations() {
        return Collections.unmodifiableList(specializations);
    }

    public void addLearner(Learner learner) {
        if (learner != null && !learners.contains(learner)) {
            learners.add(learner);
        }
    }

    public void removeLearner(Learner learner) {
        learners.remove(learner);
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

    public boolean canMentor(Learner learner) {
        if (learner.requiresAccessibilitySupport() && !isTrainedInAccessibility()) {
            return false;
        }
        return true;
    }

    public int getCurrentLearnerCount() {
        return learners.size();
    }

    public boolean isAvailable(int maxLearnersPerMentor) {
        return getCurrentLearnerCount() < maxLearnersPerMentor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Mentor)) return false;
        Mentor mentor = (Mentor) o;
        return Objects.equals(id, mentor.id) && Objects.equals(email, mentor.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email);
    }

    @Override
    public String toString() {
        return "Mentor{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", expertise='" + expertise + '\'' +
                ", trainedInAccessibility=" + trainedInAccessibility +
                '}';
    }
}
