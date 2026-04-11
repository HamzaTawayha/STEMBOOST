package com.stemboost.model;

import java.util.Map;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ExamQuestion {
    private String question;
    private Map<String, String> choices;
    private String answer;
}
