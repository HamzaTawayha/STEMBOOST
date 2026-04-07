import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { LearningPathCardComponent } from '../../components/learning-path-card/learning-path-card.component';
import { LearningPathService, LearningPath } from '../../services/learning-path.service';
import { UserService } from '../../services/user.service';
import { AuthService } from '../../services/auth.service';
import { TextToSpeechService } from '../../services/text-to-speech.service';

@Component({
  selector: 'app-all-paths',
  standalone: true,
  imports: [CommonModule, LearningPathCardComponent],
  templateUrl: './all-paths.component.html',
  styleUrls: ['./all-paths.component.scss']
})
export class AllPathsComponent implements OnInit {
  paths: LearningPath[] = [];
  filteredPaths: LearningPath[] = [];
  enrolledPathIds: Set<number> = new Set();
  loading = true;
  error = '';
  selectedDifficulty = 'all';

  constructor(
    private pathService: LearningPathService,
    private userService: UserService,
    private authService: AuthService,
    private tts: TextToSpeechService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadPaths();
    this.loadEnrolledPaths();
    this.announcePageLoad();
  }

  announcePageLoad(): void {
    this.tts.speak('All learning paths page loaded. Browse available courses.', true);
  }

  loadPaths(): void {
    this.loading = true;
    this.pathService.getAllPaths().subscribe({
      next: (paths) => {
        this.paths = paths;
        this.filteredPaths = paths;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Failed to load learning paths';
        this.loading = false;
        console.error('Error loading paths:', err);
      }
    });
  }

  loadEnrolledPaths(): void {
    const user = this.authService.currentUser();
    if (user?.id) {
      this.userService.getUserById(user.id).subscribe({
        next: (userData) => {
          this.enrolledPathIds = new Set(userData.learningPathIds || []);
        },
        error: (err) => console.error('Error loading enrolled paths:', err)
      });
    }
  }

  filterByDifficulty(difficulty: string): void {
    this.selectedDifficulty = difficulty;
    
    if (difficulty === 'all') {
      this.filteredPaths = this.paths;
      this.tts.speak('Showing all learning paths', true);
    } else {
      this.filteredPaths = this.paths.filter(p => 
        p.difficultyLevel?.toLowerCase() === difficulty.toLowerCase()
      );
      this.tts.speak(`Showing ${difficulty} level paths. ${this.filteredPaths.length} paths found.`, true);
    }
  }

  isEnrolled(pathId: number): boolean {
    return this.enrolledPathIds.has(pathId);
  }

  onEnroll(path: LearningPath): void {
    const user = this.authService.currentUser();
    if (!user?.id) {
      this.router.navigate(['/login']);
      return;
    }

    this.userService.enrollInPath(user.id, path.id).subscribe({
      next: () => {
        this.enrolledPathIds.add(path.id);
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
          this.enrolledPathIds.delete(path.id);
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
}
