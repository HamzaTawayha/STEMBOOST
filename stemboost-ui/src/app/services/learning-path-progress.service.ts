import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../environments/environment';

export interface LearningPathProgress {
  id: string;
  userId: string;
  learningPathId: number;
  completedModuleIds: string[];
  totalModules: number;
  enrollmentDate: string;
  lastAccessedDate: string;
  completionDate?: string;
  overallScore?: number;
}

@Injectable({
  providedIn: 'root'
})
export class LearningPathProgressService {
  private readonly API_URL = `${environment.apiUrl}/learning-path-progress`;
  private readonly http = inject(HttpClient);

  getProgressByUserAndPath(userId: string, pathId: number): Observable<LearningPathProgress> {
    return this.http.get<LearningPathProgress>(`${this.API_URL}/user/${userId}/path/${pathId}`);
  }

  getAllProgressForUser(userId: string): Observable<LearningPathProgress[]> {
    return this.http.get<LearningPathProgress[]>(`${this.API_URL}/user/${userId}`);
  }

  getAllProgressForPath(pathId: number): Observable<LearningPathProgress[]> {
    return this.http.get<LearningPathProgress[]>(`${this.API_URL}/path/${pathId}`);
  }

  completeModule(userId: string, pathId: number, moduleId: string): Observable<LearningPathProgress> {
    return this.http.post<LearningPathProgress>(
      `${this.API_URL}/user/${userId}/path/${pathId}/module/${moduleId}/complete`,
      {}
    );
  }

  uncompleteModule(userId: string, pathId: number, moduleId: string): Observable<LearningPathProgress> {
    return this.http.post<LearningPathProgress>(
      `${this.API_URL}/user/${userId}/path/${pathId}/module/${moduleId}/uncomplete`,
      {}
    );
  }

  updateLastAccessed(userId: string, pathId: number): Observable<LearningPathProgress> {
    return this.http.post<LearningPathProgress>(
      `${this.API_URL}/user/${userId}/path/${pathId}/access`,
      {}
    );
  }

  getProgressPercentage(progress: LearningPathProgress): number {
    if (!progress.totalModules || progress.totalModules === 0) {
      return 0;
    }
    return (progress.completedModuleIds.length / progress.totalModules) * 100;
  }

  isModuleCompleted(progress: LearningPathProgress, moduleId: string): boolean {
    return progress.completedModuleIds.includes(moduleId);
  }

  isPathCompleted(progress: LearningPathProgress): boolean {
    return !!progress.completionDate && 
           progress.completedModuleIds.length === progress.totalModules;
  }
}
