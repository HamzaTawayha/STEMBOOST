import { computed, inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../environments/environment';
import { AccessibilityService, AccessibilitySettings } from './accessibility.service';
import { LearningPathService } from './learning-path.service';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
}

export interface User {
  id: string;
  name: string;
  email: string;
  roles: string[];
  enabled: boolean;
  createdAt: string;
  updatedAt: string;
  skillLevel?: string;
  goals?: string;
  preferredPacing?: string;
  accessibilitySettings?: AccessibilitySettings;
  learningPathIds?: string[];
  mentorIds?: string[];
  opportunityIds?: string[];
}

export interface AuthResponse {
  token: string;
  user: User;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly API_URL = `${environment.apiUrl}/auth`;
  private readonly TOKEN_KEY = 'auth_token';
  private readonly USER = "user";

  private readonly http = inject(HttpClient);
  private readonly accessibilityService = inject(AccessibilityService);
  private readonly learningPathService = inject(LearningPathService);

  readonly currentUser = signal<User | null>(null);
  readonly isAuthenticated = signal<boolean>(false);
  readonly authenticatedUser = computed(() => {
    const u = this.currentUser();
    if (!u) throw new Error('Missing authenticated user');
    return u;
  });

  login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.API_URL}/login`, credentials)
      .pipe(
        tap(response => this.handleAuthSuccess(response))
      );
  }

  register(data: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.API_URL}/register`, data)
      .pipe(
        tap(response => this.handleAuthSuccess(response))
      );
  }

  logout(): void {
    this.clearSessionStorage();
    this.resetAppState();
  }

  getToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }

  patchUser(partial: Partial<User>): void {
    this.currentUser.update(u => u ? { ...u, ...partial } : u);
  }

  private handleAuthSuccess(response: AuthResponse): void {
    localStorage.setItem(this.TOKEN_KEY, response.token);
    const user: User = response.user;
    this.currentUser.set(user);
    this.accessibilityService.save(user.accessibilitySettings);
    this.isAuthenticated.set(true);
  }

  private clearSessionStorage(): void {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.USER);
  }

  private resetAppState(): void {
    this.accessibilityService.reset();
    this.learningPathService.clearPaths();
    this.currentUser.set(null);
    this.isAuthenticated.set(false);
  }
}
