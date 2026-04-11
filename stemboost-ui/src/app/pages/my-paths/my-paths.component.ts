import { AfterViewInit, Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { LearningPathCardComponent } from '../../components/learning-path-card/learning-path-card.component';
import { LearningPath, LearningPathService } from '../../services/learning-path.service';
import { UserService } from '../../services/user.service';
import { AuthService } from '../../services/auth.service';
import { TextToSpeechService } from '../../services/text-to-speech.service';
import { LearningPathProgress, LearningPathProgressService } from '../../services/learning-path-progress.service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { catchError, finalize, map, of, switchMap } from 'rxjs';

@Component({
  selector: 'app-my-paths',
  standalone: true,
  imports: [CommonModule, LearningPathCardComponent],
  templateUrl: './my-paths.component.html',
  styleUrls: ['./my-paths.component.scss']
})
export class MyPathsComponent implements AfterViewInit {
  private readonly destroyRef = inject(DestroyRef);
  private readonly userService = inject(UserService);
  private readonly authService = inject(AuthService);
  private readonly tts = inject(TextToSpeechService);
  private readonly learningPathService = inject(LearningPathService);

  private readonly router = inject(Router);
  private readonly progressService = inject(LearningPathProgressService);

  readonly enrolledPaths = signal<LearningPath[]>([]);
  readonly progressMap = signal<Map<string, LearningPathProgress>>(new Map());
  readonly loading = signal(false);
  readonly error = signal('');
  readonly hasPaths = computed(() => this.enrolledPaths().length > 0);
  readonly user = this.authService.authenticatedUser;

  ngAfterViewInit(): void {
    this.loadEnrolledPaths();
    this.announcePageLoad();
  }

  announcePageLoad(): void {
    this.tts.speak('My learning paths page loaded. View your enrolled courses.', true);
  }

  loadEnrolledPaths(): void {
    this.loading.set(true);
    this.error.set('');

    this.userService.getEnrolledPathIds(this.user().id).pipe(
      takeUntilDestroyed(this.destroyRef),
      switchMap(enrolledIds =>
        this.learningPathService.getAllPaths().pipe(
          map(allPaths => ({
            enrolledIds,
            enrolledPaths: allPaths.filter(p => enrolledIds.includes(p.id))
          }))
        )
      ),
      catchError(() => {
        this.error.set('Failed to load your enrolled paths');
        this.tts.speak('Failed to load your enrolled paths', true);
        return of({ enrolledIds: [], enrolledPaths: [] });
      }),
      finalize(() => this.loading.set(false))
    )
      .subscribe(({ enrolledPaths }) => {
        this.enrolledPaths.set(enrolledPaths);

        if (enrolledPaths.length) {
          this.tts.speak(
            `You are enrolled in ${enrolledPaths.length} learning ${enrolledPaths.length === 1 ? 'path' : 'paths'}`
          );

          this.loadProgress();
        }
      });
  }

  loadProgress(): void {
    this.progressService.getAllProgressForUser(this.user().id)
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

  onUnenroll(path: LearningPath): void {
    if (!confirm(`Are you sure you want to unenroll from ${path.title}?`)) return;

    this.loading.set(true);
    const originalPaths = this.enrolledPaths();
    this.enrolledPaths.update(paths => paths.filter(p => p.id !== path.id));

    this.userService.unenrollFromPath(this.user().id, path.id)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.loading.set(false))
      )
      .subscribe({
        next: () => this.tts.speak(`Unenrolled from ${path.title}`, true),
        error: () => {
          this.enrolledPaths.set(originalPaths);
          this.tts.speak('Failed to unenroll. Please try again.', true);
        },
      });
  }

  onViewDetails(path: LearningPath): void {
    this.router.navigate(['/paths', path.id]);
  }

  browseAllPaths(): void {
    this.router.navigate(['/paths']);
  }
}
