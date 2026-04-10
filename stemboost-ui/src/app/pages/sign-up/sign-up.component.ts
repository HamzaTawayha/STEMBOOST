import { Component, signal, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-sign-up',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './sign-up.component.html',
  styleUrl: './sign-up.component.scss',
})
export class SignUpComponent {
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);

  readonly firstName = signal('');
  readonly lastName = signal('');
  readonly email = signal('');
  readonly password = signal('');
  readonly isLoading = signal(false);
  readonly errorMessage = signal('');

  isFormValid = computed(() => {
    const emailValue = this.email();
    const passwordValue = this.password();
    const firstNameValue = this.firstName();
    const lastNameValue = this.lastName();
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return (
      emailRegex.test(emailValue) &&
      passwordValue.length >= 6 &&
      firstNameValue.trim().length > 0 &&
      lastNameValue.trim().length > 0
    );
  });

    onFirstNameChange(value: string) {
    this.firstName.set(value);
    this.errorMessage.set('');
  }

  onLastNameChange(value: string) {
    this.lastName.set(value);
    this.errorMessage.set('');
  }

  onEmailChange(value: string) {
    this.email.set(value);
    this.errorMessage.set('');
  }

  onPasswordChange(value: string) {
    this.password.set(value);
    this.errorMessage.set('');
  }

  navigateToLogin() {
    this.router.navigate(['/login']);
  }

  onSubmit() {
    if (!this.isFormValid()) {
      this.errorMessage.set('Please fill in all fields with valid values.');
      return;
    }

    this.isLoading.set(true);
    this.errorMessage.set('');

    const request = {
      name: `${this.firstName()} ${this.lastName()}`,
      email: this.email(),
      password: this.password()
    };

    this.authService.register(request).subscribe({
      next: (response) => {
        console.log('Registration successful:', response);
        this.isLoading.set(false);
        this.router.navigate(['/paths']); 
      },
      error: (error) => {
        console.error('Registration error:', error);
        this.errorMessage.set('Failed to register. Please try again.');
        this.isLoading.set(false);
      }
    });
  }
  
}
