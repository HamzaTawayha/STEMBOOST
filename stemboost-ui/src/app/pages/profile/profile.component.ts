import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AccessibilitySettingsComponent } from '../../components/accessibility-settings/accessibility-settings.component';
import { UserService } from '../../services/user.service';
import { AuthService, User } from '../../services/auth.service';
import { TextToSpeechService } from '../../services/text-to-speech.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, FormsModule, AccessibilitySettingsComponent],
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss']
})
export class ProfileComponent implements OnInit {
  user: User | null = null;
  loading = true;
  error = '';
  activeTab: 'info' | 'accessibility' = 'info';
  
  editing = false;
  editForm = {
    name: '',
    email: '',
    skillLevel: '',
    goals: '',
    preferredPacing: ''
  };
  saving = false;
  saveMessage = '';

  constructor(
    private userService: UserService,
    private authService: AuthService,
    private tts: TextToSpeechService,
    private router: Router
  ) {}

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

    this.loading = true;
    this.userService.getUserById(currentUser.id).subscribe({
      next: (userData) => {
        this.user = userData;
        this.initEditForm();
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Failed to load profile';
        this.loading = false;
        console.error('Error loading profile:', err);
      }
    });
  }

  initEditForm(): void {
    if (this.user) {
      this.editForm = {
        name: this.user.name || '',
        email: this.user.email || '',
        skillLevel: this.user.skillLevel || '',
        goals: this.user.goals || '',
        preferredPacing: this.user.preferredPacing || ''
      };
    }
  }

  switchTab(tab: 'info' | 'accessibility'): void {
    this.activeTab = tab;
    const tabName = tab === 'info' ? 'Profile Information' : 'Accessibility Settings';
    this.tts.speak(`Switched to ${tabName} tab`, true);
  }

  startEditing(): void {
    this.editing = true;
    this.initEditForm();
    this.tts.speak('Edit mode enabled', true);
  }

  cancelEditing(): void {
    this.editing = false;
    this.initEditForm();
    this.saveMessage = '';
    this.tts.speak('Edit cancelled', true);
  }

  saveProfile(): void {
    if (!this.user?.id) return;

    this.saving = true;
    this.userService.updateUser(this.user.id, this.editForm).subscribe({
      next: (updatedUser) => {
        this.user = updatedUser;
        this.editing = false;
        this.saving = false;
        this.saveMessage = 'Profile updated successfully!';
        this.tts.speak('Profile updated successfully', true);
        setTimeout(() => this.saveMessage = '', 3000);
      },
      error: (err) => {
        this.saving = false;
        this.saveMessage = 'Failed to update profile';
        this.tts.speak('Failed to update profile', true);
        console.error('Error updating profile:', err);
        setTimeout(() => this.saveMessage = '', 3000);
      }
    });
  }
}
