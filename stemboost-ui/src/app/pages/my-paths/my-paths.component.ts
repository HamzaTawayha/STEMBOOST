import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { LearningPathCardComponent } from '../../components/learning-path-card/learning-path-card.component';
import { LearningPath } from '../../services/learning-path.service';
import { UserService } from '../../services/user.service';
import { AuthService } from '../../services/auth.service';
import { TextToSpeechService } from '../../services/text-to-speech.service';

@Component({
  selector: 'app-my-paths',
  standalone: true,
  imports: [CommonModule, LearningPathCardComponent],
  templateUrl: './my-paths.component.html',
  styleUrls: ['./my-paths.component.scss']
})
export class MyPathsComponent implements OnInit {
  enrolledPaths: LearningPath[] = [];
  readonly loading = signal(false);
  readonly error = signal('');

  constructor(
    private userService: UserService,
    private authService: AuthService,
    private tts: TextToSpeechService,
    private router: Router
  ) { }

  ngOnInit(): void {
    this.loadEnrolledPaths();
    this.announcePageLoad();
  }

  announcePageLoad(): void {
    this.tts.speak('My learning paths page loaded. View your enrolled courses.', true);
  }

  loadEnrolledPaths(): void {
    const user = this.authService.currentUser();
    if (!user?.id) return;

    this.loading.set(true);
    this.userService.getEnrolledPaths(user.id).subscribe({
      next: (paths) => {
        this.enrolledPaths = paths;
        if (paths.length) {
          this.tts.speak(`You are enrolled in ${paths.length} learning ${paths.length === 1 ? 'path' : 'paths'}`);
        }
      },
      error: () => {
        this.error.set('Failed to load your enrolled paths');
        this.tts.speak('Failed to load your enrolled paths', true);
      },
      complete: () => this.loading.set(false)
    });
  }

  onUnenroll(path: LearningPath): void {
    const user = this.authService.currentUser();
    if (!user?.id) return;

    if (confirm(`Are you sure you want to unenroll from ${path.title}?`)) {
      this.userService.unenrollFromPath(user.id, path.id).subscribe({
        next: () => {
          this.enrolledPaths = this.enrolledPaths.filter(p => p.id !== path.id);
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

  browseAllPaths(): void {
    this.router.navigate(['/paths']);
  }

  trackById(index: number, path: LearningPath) {
    return path.id;
  }
}
