package com.stemboost.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccessibilityProfile {

    private Boolean screenReaderRequired;
    private Boolean keyboardNavigationOnly;
    private Boolean audioDescriptionsRequired;
    private Boolean highContrastMode;
    private Boolean tactileMaterialsRequired;
    private String visualAdjustments;
    private String preferredContentFormat;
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

    public Boolean isKeyboardNavigationOnly() {
        return keyboardNavigationOnly != null && keyboardNavigationOnly;
    }

    public Boolean isAudioDescriptionsRequired() {
        return audioDescriptionsRequired != null && audioDescriptionsRequired;
    }

    public Boolean isHighContrastMode() {
        return highContrastMode != null && highContrastMode;
    }

    public Boolean isTactileMaterialsRequired() {
        return tactileMaterialsRequired != null && tactileMaterialsRequired;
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
