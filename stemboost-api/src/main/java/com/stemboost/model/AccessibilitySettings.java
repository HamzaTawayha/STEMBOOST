package com.stemboost.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccessibilitySettings {

    private boolean textToSpeech;
    private boolean highContrast;
    private boolean keyboardNavigation;
    private boolean reducedMotion;

    private String fontSize; 

    private double speechRate;
    private double speechPitch;
    private double speechVolume;

    public AccessibilitySettings(
            boolean textToSpeech,
            boolean highContrast,
            String fontSize,
            boolean keyboardNavigation,
            boolean reducedMotion,
            double speechRate,
            double speechPitch,
            double speechVolume
    ) {
        this.textToSpeech = textToSpeech;
        this.highContrast = highContrast;
        this.fontSize = fontSize;
        this.keyboardNavigation = keyboardNavigation;
        this.reducedMotion = reducedMotion;
        this.speechRate = speechRate;
        this.speechPitch = speechPitch;
        this.speechVolume = speechVolume;
    }

    public boolean hasAnyRequirements() {
        return textToSpeech || highContrast || keyboardNavigation || reducedMotion;
    }
}