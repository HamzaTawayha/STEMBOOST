import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AccessibilitySettingsComponent } from '../../components/accessibility-settings/accessibility-settings.component';
import { UserService } from '../../services/user.service';
import { AuthService, User } from '../../services/auth.service';
import { TextToSpeechService } from '../../services/text-to-speech.service';
import { take, timer } from 'rxjs';

interface EditForm {
  name: string;
  email: string;
  skillLevel: string;
  goals: string;
  preferredPacing: string;
}
type tabs = 'info' | 'accessibility';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, FormsModule, AccessibilitySettingsComponent],
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss']
})
export class ProfileComponent implements OnInit {
  private readonly userService = inject(UserService);
  private readonly authService = inject(AuthService);
  private readonly tts = inject(TextToSpeechService);
  private readonly router = inject(Router);

  user = signal<User | null>(null);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly activeTab = signal<tabs>('info');

  readonly editing = signal(false);
  readonly editForm = signal<EditForm>({
    name: '',
    email: '',
    skillLevel: '',
    goals: '',
    preferredPacing: ''
  });
  readonly saving = signal(false);
  readonly saveMessage = signal('');

  ngOnInit(): void {
    this.loadProfile();
    this.announcePageLoad();
  }

  announcePageLoad(): void {
    this.tts.speak('Profile page loaded. View and edit your information.', true);
  }

  loadProfile(): void {
    const currentUser = this.authService.currentUser();
    if (!currentUser?.id) {
      this.router.navigate(['/login']);
      return;
    }

    this.loading.set(true);
    this.userService.getUserById(currentUser.id).subscribe({
      next: (userData) => {
        this.user.set(userData);
        this.initEditForm();
      },
      error: (err) => {
        this.error.set('Failed to load profile');
        console.error('Error loading profile:', err);
      },
      complete: () => this.loading.set(false)
    });
  }

  initEditForm(): void {
    const u = this.user();
    if (!u) return;
    const newForm: EditForm = {
      name: u.name || '',
      email: u.email || '',
      skillLevel: u.skillLevel || '',
      goals: u.goals || '',
      preferredPacing: u.preferredPacing || ''
    }
    this.editForm.set(newForm);
  }

  switchTab(tab: 'info' | 'accessibility'): void {
    this.activeTab.set(tab);
    const tabName = tab === 'info' ? 'Profile Information' : 'Accessibility Settings';
    this.tts.speak(`Switched to ${tabName} tab`, true);
  }

  startEditing(): void {
    this.editing.set(true);
    this.initEditForm();
    this.tts.speak('Edit mode enabled', true);
  }

  cancelEditing(): void {
    this.editing.set(false);
    this.initEditForm();
    this.saveMessage.set('');
    this.tts.speak('Edit cancelled', true);
  }

  saveProfile(): void {
    const id = this.user()?.id;
    if (!id) return;

    this.saving.set(true);
    this.userService.updateUser(id, this.editForm()).subscribe({
      next: (updatedUser) => {
        this.user.set(updatedUser);
        this.saveMessage.set('Profile updated successfully!');
        this.tts.speak('Profile updated successfully', true);
      },
      error: (err) => {
        this.saveMessage.set('Failed to update profile');
        this.tts.speak('Failed to update profile', true);
        console.error('Error updating profile:', err);
      },
      complete: () => {
        timer(3000).pipe(take(1)).subscribe(() => this.saveMessage.set(''));
        this.editing.set(false);
        this.saving.set(false);
      }
    });
  }
}
