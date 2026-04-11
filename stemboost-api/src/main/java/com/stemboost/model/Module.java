package com.stemboost.model;

import lombok.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = {"id", "title"})
@ToString(of = {"id", "title", "orderIndex"})
public class Module {

    private String id;

    @Setter(AccessLevel.NONE)
    private String title;

    private String description;

    private Integer orderIndex;

    @Setter(AccessLevel.NONE)
    private List<String> topics = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    private List<String> learningOutcomes = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    private Integer estimatedDurationHours;

    @Setter(AccessLevel.NONE)
    private boolean isAssessment = false;

    private String contentType;
    
    private String contentUrl;

    private List<ExamQuestion> examQuestions;
    
    private String pageRange;

    public Module(String id, String title, String description, Integer orderIndex) {
        this.id = id;
        this.setTitle(title);
        this.description = description;
        this.orderIndex = orderIndex;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Module title cannot be empty");
        }
        this.title = title.trim();
    }

    public List<String> getTopics() {
        return Collections.unmodifiableList(topics);
    }

    public List<String> getLearningOutcomes() {
        return Collections.unmodifiableList(learningOutcomes);
    }

    public void addTopic(String topic) {
        if (topic != null && !topic.trim().isEmpty() && !topics.contains(topic)) {
            topics.add(topic.trim());
        }
    }

    public void removeTopic(String topic) {
        topics.remove(topic);
    }

    public void addLearningOutcome(String outcome) {
        if (outcome != null && !outcome.trim().isEmpty() && !learningOutcomes.contains(outcome)) {
            learningOutcomes.add(outcome.trim());
        }
    }

    public void removeLearningOutcome(String outcome) {
        learningOutcomes.remove(outcome);
    }
    
    public boolean hasContent() {
        return contentUrl != null && !contentUrl.trim().isEmpty();
    }
    
    public boolean isPdfContent() {
        return "PDF".equalsIgnoreCase(contentType);
    }
    
    public boolean isVideoContent() {
        return "VIDEO".equalsIgnoreCase(contentType);
    }
    
    public boolean isExam() {
        return "EXAM".equalsIgnoreCase(contentType);
    }
}
