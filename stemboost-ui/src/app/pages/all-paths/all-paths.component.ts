import { Component, computed, inject, effect, signal, DestroyRef, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { LearningPathCardComponent } from '../../components/learning-path-card/learning-path-card.component';
import { LearningPathService, LearningPath } from '../../services/learning-path.service';
import { UserService } from '../../services/user.service';
import { AuthService } from '../../services/auth.service';
import { TextToSpeechService } from '../../services/text-to-speech.service';
import { LearningPathProgress, LearningPathProgressService } from '../../services/learning-path-progress.service';
import { catchError, finalize, forkJoin, of } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ConfirmModalComponent } from '../../components/confirm-modal-popup/confirm-modal.component';

type Difficulty = 'all' | 'beginner' | 'medium' | 'advanced';
@Component({
  selector: 'app-all-paths',
  standalone: true,
  imports: [CommonModule, LearningPathCardComponent, ConfirmModalComponent],
  templateUrl: './all-paths.component.html',
  styleUrls: ['./all-paths.component.scss']
})

export class AllPathsComponent implements AfterViewInit {
  private readonly destroyRef = inject(DestroyRef);
  readonly userService: UserService = inject(UserService);
  readonly pathService: LearningPathService = inject(LearningPathService);
  readonly tts: TextToSpeechService = inject(TextToSpeechService);
  readonly authService: AuthService = inject(AuthService);
  readonly router: Router = inject(Router);
  readonly progressService = inject(LearningPathProgressService);

  readonly paths = signal<LearningPath[]>([]);
  readonly enrolledPathIds = signal<Set<string>>(new Set());
  readonly progressMap = signal<Map<string, LearningPathProgress>>(new Map());
  readonly loading = signal(false);
  readonly userChangedFilter = signal(false);
  readonly error = signal('');
  readonly user = this.authService.authenticatedUser;
  readonly showUnenrollModal = signal(false);
  readonly selectedPath = signal<LearningPath | null>(null);
  readonly selectedDifficulty = signal<Difficulty>('all');
  readonly filteredPaths = computed(() => {
    const difficulty = this.selectedDifficulty();
    const allPaths = this.paths();

    if (difficulty === 'all') return allPaths;

    return allPaths.filter(
      p => p.difficultyLevel.toLowerCase() === difficulty
    );
  });

  private readonly announceFilterResultsEffect = effect(() => {
    if (!this.userChangedFilter() || this.loading()) return;
    const difficulty = this.selectedDifficulty();
    const count = this.filteredPaths().length;
    this.tts.speak(
      difficulty === 'all'
        ? 'Showing all learning paths'
        : `Showing ${difficulty} level paths. ${count} paths found.`,
      true
    );
  });

  ngAfterViewInit(): void {
    this.loadData();
    this.tts.speak('navigated to view all learning paths page', true);
  }

  public loadData(): void {
    this.loading.set(true);
    this.error.set('');
    const paths$ = this.pathService.getAllPaths().pipe(
      catchError(err => {
        console.error('Error loading paths:', err);
        this.error.set('Failed to load learning paths');
        return of([] as LearningPath[]);
      })
    );

    forkJoin([paths$])
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.loading.set(false))
      )
      .subscribe(([paths]) => this.paths.set(paths));

    const enrolledIds = this.user().learningPathIds ?? [];
    this.enrolledPathIds.set(new Set(enrolledIds));

    if (this.user().id && enrolledIds.length > 0) {
      this.loadProgress(this.user().id);
    }
  }

  filterByDifficulty(difficulty: Difficulty): void {
    this.selectedDifficulty.set(difficulty);
    this.userChangedFilter.set(true);
  }

  onEnroll(path: LearningPath): void {
    this.userService.enrollInPath(this.user().id, path.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.enrolledPathIds.update(ids => new Set(ids).add(path.id));
          this.tts.speak(`Successfully enrolled in ${path.title}`, true);
        },
        error: (err) => {
          this.tts.speak('Failed to enroll. Please try again.', true);
          console.error('Enrollment error:', err);
        }
      });
  }

  openUnenrollModal(path: LearningPath): void {
    this.selectedPath.set(path);
    this.showUnenrollModal.set(true);

    this.tts.speak(`Are you sure you want to unenroll from ${path.title}?`, true);
  }

  cancelUnenroll(): void {
    this.showUnenrollModal.set(false);
  }

  confirmUnenroll(): void {
    const path = this.selectedPath();
    if (!path) return;
    this.userService.unenrollFromPath(this.user().id, path.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.enrolledPathIds.update(ids => {
            const newSet = new Set(ids);
            newSet.delete(path.id);
            return newSet;
          });
          this.tts.speak(`Unenrolled from ${path.title}`, true);
        },
        error: (err) => {
          this.tts.speak('Failed to unenroll. Please try again.', true);
          console.error('Unenrollment error:', err);
        }
      });

    
    this.showUnenrollModal.set(false);
  }

  onViewDetails(path: LearningPath): void {
    this.router.navigate(['/paths', path.id]);
  }

  isPathEnrolled(pathId: string): boolean {
    return this.enrolledPathIds().has(pathId);
  }

  loadProgress(userId: string): void {
    this.progressService.getAllProgressForUser(userId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        catchError(() => of([]))
      )
      .subscribe(progressList => {
        const map = new Map<string, LearningPathProgress>();
        progressList.forEach(p => map.set(p.learningPathId, p));
        this.progressMap.set(map);
      });
  }

  getProgress(pathId: string): LearningPathProgress | undefined {
    return this.progressMap().get(pathId);
  }
}
