import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../environments/environment';

export interface Module {
  id: string;
  title: string;
  description: string;
  orderIndex: number;
  topics: string[];
  learningOutcomes: string[];
  estimatedDurationHours?: number;
  isAssessment?: boolean;
  contentType?: 'PDF' | 'VIDEO' | 'TEXT' | 'LINK';
  contentUrl?: string;
  pageRange?: string;
}

export interface LearningPath {
  id: number;
  title: string;
  description: string;
  difficultyLevel: string;
  estimatedDurationHours: number;
  durationWeeks?: number;
  courseGoals?: string;
  assessmentIds: number[];
  skills: string[];
  modules: Module[];
  prerequisites: string[];
  learningOutcomes: string[];
}

@Injectable({
  providedIn: 'root'
})
export class LearningPathService {
  private readonly API_URL = `${environment.apiUrl}/learning-paths`;
  private readonly http = inject(HttpClient);

  getAllPaths(): Observable<LearningPath[]> {
    return this.http.get<LearningPath[]>(`${this.API_URL}`);
  }

  getPathById(id: number): Observable<LearningPath> {
    return this.http.get<LearningPath>(`${this.API_URL}/${id}`);
  }

  getPathsByDifficulty(level: string): Observable<LearningPath[]> {
    return this.http.get<LearningPath[]>(`${this.API_URL}/difficulty/${level}`);
  }

  createPath(path: Partial<LearningPath>): Observable<LearningPath> {
    return this.http.post<LearningPath>(this.API_URL, path);
  }

  updatePath(id: number, path: Partial<LearningPath>): Observable<LearningPath> {
    return this.http.put<LearningPath>(`${this.API_URL}/${id}`, path);
  }

  deletePath(id: number): Observable<void> {
    return this.http.delete<void>(`${this.API_URL}/${id}`);
  }
}
