import { Component, computed, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { LearningPathCardComponent } from '../../components/learning-path-card/learning-path-card.component';
import { LearningPathService, LearningPath } from '../../services/learning-path.service';
import { UserService } from '../../services/user.service';
import { AuthService } from '../../services/auth.service';
import { TextToSpeechService } from '../../services/text-to-speech.service';
import { catchError, finalize, forkJoin, of } from 'rxjs';

type Difficulty = 'all' | 'beginner' | 'intermediate' | 'advanced';
@Component({
  selector: 'app-all-paths',
  standalone: true,
  imports: [CommonModule, LearningPathCardComponent],
  templateUrl: './all-paths.component.html',
  styleUrls: ['./all-paths.component.scss']
})

export class AllPathsComponent implements OnInit {
  paths = signal<LearningPath[]>([]);
  enrolledPathIds = signal<Set<number>>(new Set());
  readonly loading = signal(false);
  readonly error = signal('');
  selectedDifficulty = signal<Difficulty>('all');
  isPathEnrolled = (pathId: number) => computed(() => this.enrolledPathIds().has(pathId));
  filteredPaths = computed(() => {
    const difficulty = this.selectedDifficulty();
    const allPaths = this.paths();

    if (difficulty === 'all') return allPaths;

    return allPaths.filter(
      p => p.difficultyLevel?.toLowerCase() === difficulty.toLowerCase()
    );
  });

  constructor(
    private pathService: LearningPathService,
    private userService: UserService,
    private authService: AuthService,
    private tts: TextToSpeechService,
    private router: Router
  ) { }

  ngOnInit(): void {
    this.loadData();
    this.announcePageLoad();
  }

  announcePageLoad(): void {
    this.tts.speak('All learning paths page loaded. Browse available courses.', true);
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
      .pipe(finalize(() => {
        console.log('Successfully finished fetching loading paths.');
        this.loading.set(false);
      }))
      .subscribe(([paths, userData]) => {
        this.paths.set(paths);
        this.enrolledPathIds.set(new Set(userData.learningPathIds || []));
      });
  }

  filterByDifficulty(difficulty: Difficulty): void {
    this.selectedDifficulty.set(difficulty);

    const count = this.filteredPaths().length;
    this.tts.speak(
      difficulty === 'all'
        ? 'Showing all learning paths'
        : `Showing ${difficulty} level paths. ${count} paths found.`,
      true
    );
  }

  onEnroll(path: LearningPath): void {
    const user = this.authService.currentUser();
    if (!user?.id) {
      this.router.navigate(['/login']);
      return;
    }

    this.userService.enrollInPath(user.id, path.id).subscribe({
      next: () => {
        this.enrolledPathIds.update(ids => {
          const newSet = new Set(ids);
          newSet.add(path.id);
          return newSet;
        });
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
      this.userService.unenrollFromPath(user.id, path.id).subscribe({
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

  trackById(index: number, path: LearningPath) {
    return path.id;
  }

  onViewDetails(path: LearningPath): void {
    this.router.navigate(['/paths', path.id]);
  }
}
