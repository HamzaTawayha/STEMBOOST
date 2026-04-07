import { Component, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-login',
  imports: [CommonModule, FormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss'
})
export class LoginComponent {
  email = signal('');
  password = signal('');
  isLoading = signal(false);
  errorMessage = signal('');
  showPassword = signal(false);

  isFormValid = computed(() => {
    const emailValue = this.email();
    const passwordValue = this.password();
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(emailValue) && passwordValue.length >= 6;
  });

  constructor(
    private router: Router,
    private authService: AuthService
  ) {}

  onEmailChange(value: string) {
    this.email.set(value);
    this.errorMessage.set('');
  }

  onPasswordChange(value: string) {
    this.password.set(value);
    this.errorMessage.set('');
  }

  togglePasswordVisibility() {
    this.showPassword.update(current => !current);
  }

  onSubmit() {
    if (!this.isFormValid()) {
      this.errorMessage.set('Please enter a valid email and password (min 6 characters)');
      return;
    }

    this.isLoading.set(true);
    this.errorMessage.set('');

    this.authService.login({
      email: this.email(),
      password: this.password()
    }).subscribe({
      next: (response) => {
        console.log('Login successful:', response);
        this.isLoading.set(false);
      },
      error: (error) => {
        console.error('Login error:', error);
        this.errorMessage.set('Invalid email or password. Please try again.');
        this.isLoading.set(false);
      }
    });
  }
  
  navigateToSignup() {
    this.router.navigate(['/sign-up']);
  }
}
