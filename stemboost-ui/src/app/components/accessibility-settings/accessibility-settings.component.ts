import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AccessibilityService } from '../../services/accessibility.service';
import { UserService } from '../../services/user.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-accessibility-settings',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './accessibility-settings.component.html',
  styleUrls: ['./accessibility-settings.component.scss']
})
export class AccessibilitySettingsComponent implements OnInit {
  settings: any;
  saving = false;
  saveMessage = '';

  constructor(
    private accessibilityService: AccessibilityService,
    private userService: UserService,
    private authService: AuthService
  ) {
    this.settings = this.accessibilityService.settings;
  }

  ngOnInit(): void {
    this.loadUserProfile();
  }

  loadUserProfile(): void {
    const user = this.authService.currentUser();
    if (user?.id) {
      this.userService.getUserById(user.id).subscribe({
        next: (userData) => {
          if (userData.accessibilityProfile) {
            this.accessibilityService.syncWithProfile(userData.accessibilityProfile);
          }
        },
        error: (err) => console.error('Failed to load user profile', err)
      });
    }
  }

  toggleTTS(event: Event): void {
    const checked = (event.target as HTMLInputElement).checked;
    this.accessibilityService.updateSettings({ textToSpeech: checked });
  }

  toggleHighContrast(event: Event): void {
    const checked = (event.target as HTMLInputElement).checked;
    this.accessibilityService.updateSettings({ highContrast: checked });
  }

  changeFontSize(event: Event): void {
    const value = (event.target as HTMLSelectElement).value as any;
    this.accessibilityService.updateSettings({ fontSize: value });
  }

  toggleReducedMotion(event: Event): void {
    const checked = (event.target as HTMLInputElement).checked;
    this.accessibilityService.updateSettings({ reducedMotion: checked });
  }

  changeSpeechRate(event: Event): void {
    const value = parseFloat((event.target as HTMLInputElement).value);
    this.accessibilityService.updateSettings({ speechRate: value });
  }

  changeSpeechPitch(event: Event): void {
    const value = parseFloat((event.target as HTMLInputElement).value);
    this.accessibilityService.updateSettings({ speechPitch: value });
  }

  changeSpeechVolume(event: Event): void {
    const value = parseFloat((event.target as HTMLInputElement).value);
    this.accessibilityService.updateSettings({ speechVolume: value });
  }

  saveToProfile(): void {
    const user = this.authService.currentUser();
    if (!user?.id) {
      this.saveMessage = 'Please log in to save settings';
      return;
    }

    this.saving = true;
    const profile = this.accessibilityService.getProfileFromSettings();

    this.userService.updateAccessibilityProfile(user.id, profile).subscribe({
      next: () => {
        this.saving = false;
        this.saveMessage = 'Settings saved successfully!';
        setTimeout(() => this.saveMessage = '', 3000);
      },
      error: (err) => {
        this.saving = false;
        this.saveMessage = 'Failed to save settings';
        console.error('Failed to save accessibility profile', err);
        setTimeout(() => this.saveMessage = '', 3000);
      }
    });
  }

  resetSettings(): void {
    if (confirm('Are you sure you want to reset all accessibility settings to default?')) {
      this.accessibilityService.reset();
      this.saveMessage = 'Settings reset to default';
      setTimeout(() => this.saveMessage = '', 3000);
    }
  }
}
