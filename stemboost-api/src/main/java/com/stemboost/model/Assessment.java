package com.stemboost.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "assessments")
@NoArgsConstructor
public class Assessment {

    @Getter

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    private AssessmentType type;

    private Integer maxScore;

    private Boolean accessibleFormat;

    @Column(length = 1000)
    private String alternativeFormats;

    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "learning_path_id")
    private LearningPath learningPath;

    public Assessment(String title, String description, AssessmentType type, Integer maxScore) {
        this.setTitle(title);
        this.description = description;
        this.type = type;
        this.setMaxScore(maxScore);
        this.accessibleFormat = false;
        this.createdAt = LocalDateTime.now();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        this.title = title.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public AssessmentType getType() {
        return type;
    }

    public void setType(AssessmentType type) {
        this.type = type;
    }

    public Integer getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(Integer maxScore) {
        if (maxScore != null && maxScore <= 0) {
            throw new IllegalArgumentException("Max score must be positive");
        }
        this.maxScore = maxScore;
    }

    public Boolean isAccessibleFormat() {
        return accessibleFormat != null && accessibleFormat;
    }

    public void setAccessibleFormat(Boolean accessibleFormat) {
        this.accessibleFormat = accessibleFormat;
    }

    public String getAlternativeFormats() {
        return alternativeFormats;
    }

    public void setAlternativeFormats(String alternativeFormats) {
        this.alternativeFormats = alternativeFormats;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LearningPath getLearningPath() {
        return learningPath;
    }

    public void setLearningPath(LearningPath learningPath) {
        this.learningPath = learningPath;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public boolean hasAlternativeFormats() {
        return alternativeFormats != null && !alternativeFormats.trim().isEmpty();
    }

    public boolean isOral() {
        return type == AssessmentType.ORAL_PRESENTATION;
    }

    public boolean isPractical() {
        return type == AssessmentType.PRACTICAL_EXERCISE || 
               type == AssessmentType.PROJECT ||
               type == AssessmentType.PORTFOLIO_REVIEW;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Assessment)) return false;
        Assessment that = (Assessment) o;
        return Objects.equals(id, that.id) && Objects.equals(title, that.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title);
    }

    @Override
    public String toString() {
        return "Assessment{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", type=" + type +
                ", maxScore=" + maxScore +
                ", accessibleFormat=" + accessibleFormat +
                '}';
    }

    public enum AssessmentType {
        QUIZ,
        PROJECT,
        PRACTICAL_EXERCISE,
        ORAL_PRESENTATION,
        PORTFOLIO_REVIEW
    }
}
