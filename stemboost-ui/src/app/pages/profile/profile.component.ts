import { AfterViewInit, Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { AccessibilitySettingsComponent } from '../../components/accessibility-settings/accessibility-settings.component';
import { UserService } from '../../services/user.service';
import { AuthService, User } from '../../services/auth.service';
import { TextToSpeechService } from '../../services/text-to-speech.service';
import { finalize } from 'rxjs';

type Tabs = 'info' | 'accessibility';
type SaveState = 'idle' | 'success' | 'failed';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, AccessibilitySettingsComponent],
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss']
})
export class ProfileComponent implements AfterViewInit {
  private readonly userService = inject(UserService);
  private readonly authService = inject(AuthService);
  private readonly tts = inject(TextToSpeechService);
  private readonly fb = inject(FormBuilder);

  readonly user = this.authService.authenticatedUser;

  readonly activeTab = signal<Tabs>('info');
  readonly editing = signal(false);
  readonly saving = signal(false);
  readonly saveState = signal<SaveState>('idle');

  readonly form = this.fb.nonNullable.group({
    name: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    skillLevel: [''],
    goals: [''],
    preferredPacing: ['']
  });

  readonly saveMessage = computed(() => {
    switch (this.saveState()) {
      case 'success':
        return 'Profile updated successfully!';
      case 'failed':
        return 'Failed to update profile!';
      default:
        return '';
    }
  });

  ngAfterViewInit(): void {
    this.tts.speak('navigated to profile page', true);
  }

  startEditing(): void {
    const u = this.user();
    this.form.patchValue({
      name: u.name ?? '',
      email: u.email ?? '',
      skillLevel: u.skillLevel ?? '',
      goals: u.goals ?? '',
      preferredPacing: u.preferredPacing ?? ''
    });

    this.editing.set(true);
    this.saveState.set('idle');

    this.tts.speak('Edit mode enabled', true);
  }

  cancelEditing(): void {
    this.editing.set(false);
    this.form.reset();
    this.saveState.set('idle');

    this.tts.speak('Edit cancelled', true);
  }

  switchTab(tab: Tabs): void {
    this.activeTab.set(tab);
    this.tts.speak(`tab ${tab} selected`, true);
  }

  saveProfile(): void {
    this.saving.set(true);

    this.userService.updateUser({
      id: this.user().id,
      ...this.form.getRawValue()
    }).pipe(
      finalize(() => {
        this.saving.set(false);
        this.editing.set(false);
      })
    )
      .subscribe({
        next: (updatedUser: User) => {
          this.authService.currentUser.set(updatedUser);
          this.saveState.set('success');
          this.tts.speak(this.saveMessage(), true);
        },
        error: (err) => {
          this.saveState.set('failed');
          console.error(err);
          this.tts.speak(this.saveMessage(), true);
        }
      });
  }
}