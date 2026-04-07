import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../environments/environment';
import { User } from './auth.service';
import { LearningPath } from './learning-path.service';
import { AccessibilityProfile } from './accessibility.service';

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private readonly API_URL = `${environment.apiUrl}/users`;

  constructor(private http: HttpClient) {}

  getUserById(id: string): Observable<User> {
    return this.http.get<User>(`${this.API_URL}/${id}`);
  }

  updateUser(id: string, user: Partial<User>): Observable<User> {
    return this.http.put<User>(`${this.API_URL}/${id}`, user);
  }

  deleteUser(id: string): Observable<void> {
    return this.http.delete<void>(`${this.API_URL}/${id}`);
  }

  enrollInPath(userId: string, pathId: number): Observable<void> {
    return this.http.post<void>(`${this.API_URL}/${userId}/learning-paths/${pathId}`, {});
  }

  unenrollFromPath(userId: string, pathId: number): Observable<void> {
    return this.http.delete<void>(`${this.API_URL}/${userId}/learning-paths/${pathId}`);
  }

  assignMentor(userId: string, mentorId: number): Observable<void> {
    return this.http.post<void>(`${this.API_URL}/${userId}/mentors/${mentorId}`, {});
  }

  removeMentor(userId: string, mentorId: number): Observable<void> {
    return this.http.delete<void>(`${this.API_URL}/${userId}/mentors/${mentorId}`);
  }

  applyToOpportunity(userId: string, opportunityId: number): Observable<void> {
    return this.http.post<void>(`${this.API_URL}/${userId}/opportunities/${opportunityId}`, {});
  }

  withdrawFromOpportunity(userId: string, opportunityId: number): Observable<void> {
    return this.http.delete<void>(`${this.API_URL}/${userId}/opportunities/${opportunityId}`);
  }

  getRecommendedPaths(userId: string): Observable<LearningPath[]> {
    return this.http.get<LearningPath[]>(`${this.API_URL}/${userId}/recommended-paths`);
  }

  getEnrolledPaths(userId: string): Observable<LearningPath[]> {
    return this.http.get<LearningPath[]>(`${this.API_URL}/${userId}/enrolled-paths`);
  }

  getCompatibleMentors(userId: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.API_URL}/${userId}/compatible-mentors`);
  }

  getCompatibleOpportunities(userId: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.API_URL}/${userId}/compatible-opportunities`);
  }

  updateAccessibilityProfile(userId: string, profile: AccessibilityProfile): Observable<User> {
    return this.http.put<User>(`${this.API_URL}/${userId}`, {
      accessibilityProfile: profile
    });
  }
}
