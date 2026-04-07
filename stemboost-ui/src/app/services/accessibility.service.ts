import { Injectable, signal } from '@angular/core';
import { TextToSpeechService } from './text-to-speech.service';
import { ThemeService } from './theme.service';

export interface AccessibilitySettings {
  textToSpeech: boolean;
  highContrast: boolean;
  fontSize: 'normal' | 'large' | 'extra-large';
  keyboardNavigation: boolean;
  reducedMotion: boolean;
  speechRate: number;
  speechPitch: number;
  speechVolume: number;
}

export interface AccessibilityProfile {
  screenReaderRequired?: boolean;
  keyboardNavigationOnly?: boolean;
  audioDescriptionsRequired?: boolean;
  highContrastMode?: boolean;
  tactileMaterialsRequired?: boolean;
  visualAdjustments?: string;
  preferredContentFormat?: string;
  additionalAccommodations?: string;
}

@Injectable({
  providedIn: 'root'
})
export class AccessibilityService {
  private readonly SETTINGS_KEY = 'accessibility-settings';
  
  settings = signal<AccessibilitySettings>({
    textToSpeech: false,
    highContrast: false,
    fontSize: 'normal',
    keyboardNavigation: true,
    reducedMotion: false,
    speechRate: 1.0,
    speechPitch: 1.0,
    speechVolume: 1.0
  });

  constructor(
    private tts: TextToSpeechService,
    private theme: ThemeService
  ) {
    this.loadSettings();
    this.applySettings();
  }

  updateSettings(settings: Partial<AccessibilitySettings>): void {
    this.settings.update(current => ({ ...current, ...settings }));
    this.saveSettings();
    this.applySettings();
  }

  private applySettings(): void {
    const settings = this.settings();

    if (settings.textToSpeech) {
      this.tts.enable();
      this.tts.setRate(settings.speechRate);
      this.tts.setPitch(settings.speechPitch);
      this.tts.setVolume(settings.speechVolume);
    } else {
      this.tts.disable();
    }

    if (settings.highContrast) {
      this.theme.setTheme('high-contrast');
    } else {
      this.theme.setTheme('default');
    }

    document.body.setAttribute('data-font-size', settings.fontSize);

    if (settings.reducedMotion) {
      document.body.classList.add('reduce-motion');
    } else {
      document.body.classList.remove('reduce-motion');
    }
  }

  private saveSettings(): void {
    localStorage.setItem(this.SETTINGS_KEY, JSON.stringify(this.settings()));
  }

  private loadSettings(): void {
    const saved = localStorage.getItem(this.SETTINGS_KEY);
    if (saved) {
      try {
        const settings = JSON.parse(saved);
        this.settings.set(settings);
      } catch (e) {
        console.error('Failed to load accessibility settings', e);
      }
    }
  }

  syncWithProfile(profile: AccessibilityProfile): void {
    this.updateSettings({
      textToSpeech: profile.screenReaderRequired || false,
      highContrast: profile.highContrastMode || false,
      keyboardNavigation: profile.keyboardNavigationOnly || false
    });
  }

  getProfileFromSettings(): AccessibilityProfile {
    const settings = this.settings();
    return {
      screenReaderRequired: settings.textToSpeech,
      highContrastMode: settings.highContrast,
      keyboardNavigationOnly: settings.keyboardNavigation
    };
  }

  reset(): void {
    this.settings.set({
      textToSpeech: false,
      highContrast: false,
      fontSize: 'normal',
      keyboardNavigation: true,
      reducedMotion: false,
      speechRate: 1.0,
      speechPitch: 1.0,
      speechVolume: 1.0
    });
    this.saveSettings();
    this.applySettings();
  }
}
