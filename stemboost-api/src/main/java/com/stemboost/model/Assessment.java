package com.stemboost.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = {"id", "title"})
@ToString(of = {"id", "title", "type", "maxScore", "accessibleFormat"})
@Document(collection = "assessments")
public class Assessment {

    @Id
    private Long id;

    @Setter(AccessLevel.NONE)
    private String title;

    private String description;
    private AssessmentType type;

    @Setter(AccessLevel.NONE)
    private Integer maxScore;

    private Boolean accessibleFormat;
    private String alternativeFormats;
    private LocalDateTime createdAt;
    private Long learningPathId;

    public Assessment(String title, String description, AssessmentType type, Integer maxScore) {
        this.setTitle(title);
        this.description = description;
        this.type = type;
        this.setMaxScore(maxScore);
        this.accessibleFormat = false;
        this.createdAt = LocalDateTime.now();
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        this.title = title.trim();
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

    public void onCreate() {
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

    public enum AssessmentType {
        QUIZ,
        PROJECT,
        PRACTICAL_EXERCISE,
        ORAL_PRESENTATION,
        PORTFOLIO_REVIEW
    }
}
