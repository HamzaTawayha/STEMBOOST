import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder } from '@angular/forms';
import { debounceTime, finalize } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import { AccessibilityService, AccessibilitySettings } from '../../services/accessibility.service';
import { AuthService } from '../../services/auth.service';
import { TextToSpeechService } from '../../services/text-to-speech.service';
import { UserService } from '../../services/user.service';
import { ConfirmModalComponent } from '../confirm-modal-popup/confirm-modal.component';

@Component({
  selector: 'app-accessibility-settings',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, ConfirmModalComponent],
  templateUrl: './accessibility-settings.component.html',
  styleUrls: ['./accessibility-settings.component.scss']
})
export class AccessibilitySettingsComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  private readonly accessibilityService = inject(AccessibilityService);
  private readonly userService = inject(UserService);
  private readonly authService = inject(AuthService);
  private readonly tts = inject(TextToSpeechService);

  readonly user = this.authService.authenticatedUser;
  readonly saving = signal(false);
  readonly saveMessage = signal('');
  readonly showResetModal = signal(false);

  readonly form = this.fb.nonNullable.group<AccessibilitySettings>({
    textToSpeech: false,
    highContrast: false,
    keyboardNavigation: true,
    reducedMotion: false,
    fontSize: 'normal',
    speechRate: 1,
    speechPitch: 1,
    speechVolume: 1
  });
  readonly c = this.form.controls;

  ngOnInit() {
    const settings = this.accessibilityService.load();

    this.form.patchValue(settings, { emitEvent: false });
    this.accessibilityService.apply(settings);

    let previous = this.form.getRawValue();

    this.form.valueChanges
      .pipe(
        debounceTime(150),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(() => {
        const value = this.form.getRawValue();
        this.accessibilityService.apply(value);

        this.checkboxChange(value.textToSpeech, previous.textToSpeech, 'text to speech');
        this.checkboxChange(value.highContrast, previous.highContrast, 'high contrast');
        this.checkboxChange(value.reducedMotion, previous.reducedMotion, 'reduced motion');
        this.checkboxChange(value.keyboardNavigation, previous.keyboardNavigation, 'keyboard navigation');
        this.numberChange(value.speechRate, previous.speechRate, 'speech rate');
        this.numberChange(value.speechPitch, previous.speechPitch, 'speech pitch');
        this.numberChange(value.speechVolume * 100, previous.speechVolume * 100, 'speech volume');
        this.stringChange(value.fontSize, previous.fontSize, 'font size');

        previous = value;
      });
  }

  private numberChange(value: number, previousValue: number, field: string): void {
    if (value !== previousValue) {
      const increaseDecrease = value > previousValue ? 'increased' : 'decreased';
      this.tts.speak(
        `${field} ${increaseDecrease} to ${value}`, true
      );
    }
  }

  private checkboxChange(value: boolean, previousVal: boolean, field: string): void {
    if (value !== previousVal) {
      this.tts.speak(
        `${field} ${value ? 'enabled' : 'disabled'}`,
        true
      );
    }
  }

  private stringChange(value: string, previousVal: string, field: string): void {
    if (value !== previousVal) {
      this.tts.speak(
        `${field} changed to ${value}`, true
      );
    }
  }

  save(): void {
    const settings = this.form.getRawValue();

    this.saving.set(true);

    this.accessibilityService.save(settings);

    this.userService.updateUser({
      id: this.user().id,
      accessibilitySettings: settings
    })
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.saving.set(false))
      )
      .subscribe({
        next: () => {
          this.setMessage('Settings saved successfully!');
          this.tts.speak('profile saved successfully', true);
        },
        error: (err) => {
          console.error(err);
          this.setMessage('Failed to save settings');
          this.tts.speak('failed to update profile', false);
        }
      });
  }

  openResetModal() {
    this.tts.speak('Are you sure you want to reset settings?', true);
    this.showResetModal.set(true);
  }

  cancelReset() {
    this.tts.speak('cancelling reset to default');
    this.showResetModal.set(false);
  }

  confirmReset() {
    const defaults = this.accessibilityService.reset();
    this.form.reset(defaults);

    this.tts.speak('Settings reset to default', true);
    this.showResetModal.set(false);
  }

  private setMessage(message: string): void {
    this.saveMessage.set(message);

    setTimeout(() => {
      this.saveMessage.set('');
    }, 3000);
  }
}