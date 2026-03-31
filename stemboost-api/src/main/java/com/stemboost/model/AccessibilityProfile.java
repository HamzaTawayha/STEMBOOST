package com.stemboost.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "accessibility_profiles")
@NoArgsConstructor
public class AccessibilityProfile {

    @Getter

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Boolean screenReaderRequired;

    private Boolean keyboardNavigationOnly;

    private Boolean audioDescriptionsRequired;

    private Boolean highContrastMode;

    private Boolean tactileMaterialsRequired;

    private String visualAdjustments;

    private String preferredContentFormat;

    @Column(length = 1000)
    private String additionalAccommodations;

    public AccessibilityProfile(Boolean screenReaderRequired, Boolean keyboardNavigationOnly,
                               Boolean audioDescriptionsRequired, Boolean highContrastMode,
                               Boolean tactileMaterialsRequired) {
        this.screenReaderRequired = screenReaderRequired != null && screenReaderRequired;
        this.keyboardNavigationOnly = keyboardNavigationOnly != null && keyboardNavigationOnly;
        this.audioDescriptionsRequired = audioDescriptionsRequired != null && audioDescriptionsRequired;
        this.highContrastMode = highContrastMode != null && highContrastMode;
        this.tactileMaterialsRequired = tactileMaterialsRequired != null && tactileMaterialsRequired;
    }

    public Boolean isScreenReaderRequired() {
        return screenReaderRequired != null && screenReaderRequired;
    }

    public void setScreenReaderRequired(Boolean screenReaderRequired) {
        this.screenReaderRequired = screenReaderRequired;
    }

    public Boolean isKeyboardNavigationOnly() {
        return keyboardNavigationOnly != null && keyboardNavigationOnly;
    }

    public void setKeyboardNavigationOnly(Boolean keyboardNavigationOnly) {
        this.keyboardNavigationOnly = keyboardNavigationOnly;
    }

    public Boolean isAudioDescriptionsRequired() {
        return audioDescriptionsRequired != null && audioDescriptionsRequired;
    }

    public void setAudioDescriptionsRequired(Boolean audioDescriptionsRequired) {
        this.audioDescriptionsRequired = audioDescriptionsRequired;
    }

    public Boolean isHighContrastMode() {
        return highContrastMode != null && highContrastMode;
    }

    public void setHighContrastMode(Boolean highContrastMode) {
        this.highContrastMode = highContrastMode;
    }

    public Boolean isTactileMaterialsRequired() {
        return tactileMaterialsRequired != null && tactileMaterialsRequired;
    }

    public void setTactileMaterialsRequired(Boolean tactileMaterialsRequired) {
        this.tactileMaterialsRequired = tactileMaterialsRequired;
    }

    public String getVisualAdjustments() {
        return visualAdjustments;
    }

    public void setVisualAdjustments(String visualAdjustments) {
        this.visualAdjustments = visualAdjustments;
    }

    public String getPreferredContentFormat() {
        return preferredContentFormat;
    }

    public void setPreferredContentFormat(String preferredContentFormat) {
        this.preferredContentFormat = preferredContentFormat;
    }

    public String getAdditionalAccommodations() {
        return additionalAccommodations;
    }

    public void setAdditionalAccommodations(String additionalAccommodations) {
        this.additionalAccommodations = additionalAccommodations;
    }

    public boolean hasAnyRequirements() {
        return isScreenReaderRequired() ||
               isKeyboardNavigationOnly() ||
               isAudioDescriptionsRequired() ||
               isHighContrastMode() ||
               isTactileMaterialsRequired();
    }

    public boolean requiresVisualAccommodations() {
        return isScreenReaderRequired() || isHighContrastMode() || 
               (visualAdjustments != null && !visualAdjustments.isEmpty());
    }

    public boolean requiresAlternativeContent() {
        return isAudioDescriptionsRequired() || isTactileMaterialsRequired() ||
               (preferredContentFormat != null && !preferredContentFormat.isEmpty());
    }
}
