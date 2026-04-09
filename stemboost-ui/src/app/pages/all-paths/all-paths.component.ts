import { Component, computed, inject, effect, signal, DestroyRef, OnInit } from '@angular/core';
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

type Difficulty = 'all' | 'beginner' | 'intermediate' | 'advanced';
@Component({
  selector: 'app-all-paths',
  standalone: true,
  imports: [CommonModule, LearningPathCardComponent],
  templateUrl: './all-paths.component.html',
  styleUrls: ['./all-paths.component.scss']
})

export class AllPathsComponent implements OnInit {
  private readonly destroyRef = inject(DestroyRef);
  readonly userService: UserService = inject(UserService);
  readonly pathService: LearningPathService = inject(LearningPathService);
  readonly tts: TextToSpeechService = inject(TextToSpeechService);
  readonly authService: AuthService = inject(AuthService);
  readonly router: Router = inject(Router);

  readonly paths = signal<LearningPath[]>([]);
  readonly enrolledPathIds = signal<Set<number>>(new Set());
  readonly progressMap = signal<Map<number, LearningPathProgress>>(new Map());
  readonly loading = signal(false);
  readonly userChangedFilter = signal(false);
  readonly error = signal('');
  readonly selectedDifficulty = signal<Difficulty>('all');
  readonly progressService = inject(LearningPathProgressService);
  readonly filteredPaths = computed(() => {
    const difficulty = this.selectedDifficulty();
    const allPaths = this.paths();
    if (difficulty === 'all') return allPaths;
    return allPaths.filter(
      p => p.difficultyLevel === difficulty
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

  ngOnInit(): void {
    this.loadData();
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

    const user = this.authService.currentUser();
    const enrolled$ = user?.id
      ? this.userService.getUserById(user.id).pipe(
        catchError(err => {
          console.error('Error loading enrolled paths:', err);
          return of({ learningPathIds: [] as number[] });
        })
      )
      : of({ learningPathIds: [] as number[] });

    forkJoin([paths$, enrolled$])
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => {
          this.loading.set(false);
        })
      )
      .subscribe(([paths, userData]) => {
        this.paths.set(paths);
        this.enrolledPathIds.set(new Set(userData.learningPathIds || []));
        if (user?.id && userData.learningPathIds && userData.learningPathIds.length > 0) {
          this.loadProgress(user.id);
        }
      });
  }

  filterByDifficulty(difficulty: Difficulty): void {
    this.selectedDifficulty.set(difficulty);
    this.userChangedFilter.set(true);
  }

  onEnroll(path: LearningPath): void {
    const user = this.authService.currentUser();
    if (!user?.id) {
      this.router.navigate(['/login']);
      return;
    }

    this.userService.enrollInPath(user.id, path.id)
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

  onUnenroll(path: LearningPath): void {
    const user = this.authService.currentUser();
    if (!user?.id) return;

    if (confirm(`Are you sure you want to unenroll from ${path.title}?`)) {
      this.userService.unenrollFromPath(user.id, path.id)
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
    }
  }

  onViewDetails(path: LearningPath): void {
    this.router.navigate(['/paths', path.id]);
  }

  isPathEnrolled(pathId: number): boolean {
    return this.enrolledPathIds().has(pathId);
  }

  loadProgress(userId: string): void {
    this.progressService.getAllProgressForUser(userId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        catchError(() => of([]))
      )
      .subscribe(progressList => {
        const map = new Map<number, LearningPathProgress>();
        progressList.forEach(p => map.set(p.learningPathId, p));
        this.progressMap.set(map);
      });
  }

  getProgress(pathId: number): LearningPathProgress | undefined {
    return this.progressMap().get(pathId);
  }
}
