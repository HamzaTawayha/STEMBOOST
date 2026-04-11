import { inject, Injectable } from '@angular/core';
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

@Injectable({ providedIn: 'root' })
export class AccessibilityService {
  private readonly STORAGE_KEY = 'accessibility-settings';

  private readonly tts = inject(TextToSpeechService);
  private readonly theme = inject(ThemeService);


  load(): AccessibilitySettings {
    const saved = localStorage.getItem(this.STORAGE_KEY);

    if (!saved) return this.defaultSettings();

    try {
      return { ...this.defaultSettings(), ...JSON.parse(saved) };
    } catch {
      return this.defaultSettings();
    }
  }

  save(settings: AccessibilitySettings | undefined): void {
    if (!settings) settings = this.defaultSettings();
    localStorage.setItem(this.STORAGE_KEY, JSON.stringify(settings));
    this.apply(settings);
  }

  apply(settings: AccessibilitySettings): void {
    if (settings.textToSpeech) {
      this.tts.enable();
      this.tts.setRate(settings.speechRate);
      this.tts.setPitch(settings.speechPitch);
      this.tts.setVolume(settings.speechVolume);
    } else {
      this.tts.disable();
    }

    this.theme.setTheme(settings.highContrast ? 'high-contrast' : 'default');

    document.body.setAttribute('data-font-size', settings.fontSize);

    document.body.classList.toggle('reduce-motion', settings.reducedMotion);
  }

  reset(): AccessibilitySettings {
    const defaults = this.defaultSettings();
    this.save(defaults);
    return defaults;
  }

  private defaultSettings(): AccessibilitySettings {
    return {
      textToSpeech: false,
      highContrast: false,
      fontSize: 'normal',
      keyboardNavigation: true,
      reducedMotion: false,
      speechRate: 1,
      speechPitch: 1,
      speechVolume: 1
    };
  }
}