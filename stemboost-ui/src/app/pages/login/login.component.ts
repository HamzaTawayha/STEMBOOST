import { Component, signal, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { AccessibilityService } from '../../services/accessibility.service';
import { TextToSpeechService } from '../../services/text-to-speech.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss'
})
export class LoginComponent {
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  private readonly accessibilityService = inject(AccessibilityService);
  private readonly tts = inject(TextToSpeechService);

  readonly email = signal('');
  readonly password = signal('');
  readonly isLoading = signal(false);
  readonly errorMessage = signal('');
  readonly showPassword = signal(false);
  readonly textToSpeechEnabled = signal(this.accessibilityService.load().textToSpeech);

  isFormValid = computed(() => {
    const emailValue = this.email();
    const passwordValue = this.password();
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(emailValue) && passwordValue.length >= 6;
  });

  private returnUrl: string = '/my-paths';

  constructor() {
    this.returnUrl = this.route.snapshot.queryParams['returnUrl'] || '/paths';
  }

  onEmailChange(value: string) {
    this.email.set(value);
    this.errorMessage.set('');
  }

  announceField(fieldName: string) {
    this.tts.speak(`${fieldName} field`, true);
  }

  onPasswordChange(value: string) {
    this.password.set(value);
    this.errorMessage.set('');
  }

  togglePasswordVisibility() {
    this.showPassword.update(current => !current);
    this.tts.speak(
      this.showPassword() ? 'Password is now visible' : 'Password is now hidden',
      true
    );
  }

  toggleTextToSpeech() {
    const nextValue = !this.textToSpeechEnabled();
    const settings = this.accessibilityService.load();

    this.textToSpeechEnabled.set(nextValue);
    this.accessibilityService.save({
      ...settings,
      textToSpeech: nextValue
    });

    if (nextValue) {
      this.tts.speak('Text to speech enabled for the login page', true);
    } else {
      this.tts.speakFree('Text to speech disabled', true);
    }
  }

  onSubmit() {
    if (!this.isFormValid()) {
      this.errorMessage.set('Please enter a valid email and password (min 6 characters)');
      this.tts.speak('Please enter a valid email and password with at least 6 characters', true);
      return;
    }

    this.isLoading.set(true);
    this.errorMessage.set('');
    this.tts.speak('Signing in', true);

    this.authService.login({
      email: this.email(),
      password: this.password()
    }).subscribe({
      next: (response) => {
        console.log('Login successful:', response);
        this.isLoading.set(false);
        this.tts.speak('Login successful. Redirecting now.', true);
        this.router.navigateByUrl(this.returnUrl);
      },
      error: (error) => {
        console.error('Login error:', error);
        this.errorMessage.set('Invalid email or password. Please try again.');
        this.isLoading.set(false);
        this.tts.speak('Invalid email or password. Please try again.', true);
      }
    });
  }
  
  navigateToSignup() {
    this.tts.speak('Opening sign up page', true);
    this.router.navigate(['/sign-up']);
  }

  onForgotPassword() {
    // TODO: Implement forgot password functionality
    console.log('Forgot password clicked');
    this.tts.speak('Forgot password functionality is coming soon', true);
    alert('Forgot password functionality coming soon!');
  }
}
