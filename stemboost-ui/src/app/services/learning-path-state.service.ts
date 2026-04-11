import { Injectable, signal, computed, inject, DestroyRef } from '@angular/core';
import { LearningPath, LearningPathService } from './learning-path.service';
import { LearningPathProgress, LearningPathProgressService } from './learning-path-progress.service';
import { UserService } from './user.service';
import { AuthService } from './auth.service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { catchError, finalize, forkJoin, of } from 'rxjs';

export interface PathWithProgress {
  path: LearningPath;
  isEnrolled: boolean;
  progress?: LearningPathProgress;
}

@Injectable({
  providedIn: 'root'
})
export class LearningPathStateService {
  private readonly destroyRef = inject(DestroyRef);
  private readonly pathService = inject(LearningPathService);
  private readonly progressService = inject(LearningPathProgressService);
  private readonly userService = inject(UserService);
  private readonly authService = inject(AuthService);

  private readonly allPaths = signal<LearningPath[]>([]);
  private readonly enrolledPathIds = signal<Set<string>>(new Set());
  private readonly progressMap = signal<Map<string, LearningPathProgress>>(new Map());
  readonly loading = signal(false);
  readonly error = signal('');

  readonly pathsWithProgress = computed<PathWithProgress[]>(() => {
    const paths = this.allPaths();
    const enrolled = this.enrolledPathIds();
    const progress = this.progressMap();

    return paths.map(path => ({
      path,
      isEnrolled: enrolled.has(String(path.id)),
      progress: progress.get(String(path.id))
    }));
  });

  readonly enrolledPaths = computed(() =>
    this.pathsWithProgress().filter(p => p.isEnrolled)
  );

  readonly unenrolledPaths = computed(() =>
    this.pathsWithProgress().filter(p => !p.isEnrolled)
  );

  readonly pathsByDifficulty = (difficulty: string) => computed(() => {
    if (difficulty === 'all') return this.pathsWithProgress();
    return this.pathsWithProgress().filter(
      p => p.path.difficultyLevel.toLowerCase() === difficulty.toLowerCase()
    );
  });

  loadAllData(): void {
    this.loading.set(true);
    this.error.set('');

    const paths$ = this.pathService.getAllPaths().pipe(
      catchError(err => {
        console.error('Error loading paths:', err);
        this.error.set('Failed to load learning paths');
        return of([]);
      })
    );

    const user = this.authService.authenticatedUser();

    forkJoin([paths$])
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.loading.set(false))
      )
      .subscribe(([paths]) => {
        this.allPaths.set(paths);

        const enrolledIds = user.learningPathIds ?? [];
        this.enrolledPathIds.set(new Set(enrolledIds));

        if (user.id && enrolledIds.length > 0) {
          this.loadProgress(user.id);
        }
      });
  }

  private loadProgress(userId: string): void {
    this.progressService.getAllProgressForUser(userId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        catchError(() => of([]))
      )
      .subscribe(progressList => {
        const map = new Map<string, LearningPathProgress>();
        progressList.forEach(p => map.set(String(p.learningPathId), p));
        this.progressMap.set(map);
      });
  }

  enrollInPath(pathId: string): void {
    const user = this.authService.authenticatedUser();
    if (!user.id) return;

    this.userService.enrollInPath(user.id, pathId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          const pathIdStr = String(pathId);
          this.enrolledPathIds.update(ids => {
            const newSet = new Set(ids);
            newSet.add(pathIdStr);
            return newSet;
          });

          this.authService.currentUser.update(u => {
            if (!u) return u;
            return {
              ...u,
              learningPathIds: Array.from(this.enrolledPathIds())
            };
          });

          const path = this.allPaths().find(p => p.id === pathId);
          if (path && user.id) {
            this.loadProgress(user.id);
          }
        },
        error: (err) => {
          console.error('Enrollment error:', err);
          this.error.set('Failed to enroll. Please try again.');
        }
      });
  }

  unenrollFromPath(pathId: string): void {
    const user = this.authService.authenticatedUser();
    if (!user.id) return;

    this.userService.unenrollFromPath(user.id, pathId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          const pathIdStr = String(pathId);
          this.enrolledPathIds.update(ids => {
            const newSet = new Set(ids);
            newSet.delete(pathIdStr);
            return newSet;
          });

          this.authService.currentUser.update(u => {
            if (!u) return u;
            return {
              ...u,
              learningPathIds: Array.from(this.enrolledPathIds())
            };
          });

          this.progressMap.update(map => {
            const newMap = new Map(map);
            newMap.delete(pathIdStr);
            return newMap;
          });
        },
        error: (err) => {
          console.error('Unenrollment error:', err);
          this.error.set('Failed to unenroll. Please try again.');
        }
      });
  }

  getPathWithProgress(pathId: string): PathWithProgress | undefined {
    return this.pathsWithProgress().find(p => p.path.id === pathId);
  }

  isEnrolled(pathId: string): boolean {
    return this.enrolledPathIds().has(String(pathId));
  }

  getProgress(pathId: string): LearningPathProgress | undefined {
    return this.progressMap().get(String(pathId));
  }

  refreshProgress(pathId: string): void {
    const user = this.authService.authenticatedUser();
    if (!user || !user.id) return;

    this.progressService.getProgressByUserAndPath(user.id, pathId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        catchError(() => of(null))
      )
      .subscribe(progress => {
        if (progress) {
          this.progressMap.update(map => {
            const newMap = new Map(map);
            newMap.set(String(pathId), progress);
            return newMap;
          });
        }
      });
  }
}
