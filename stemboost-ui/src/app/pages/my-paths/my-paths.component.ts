import { Component, OnInit } from '@angular/core';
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
  loading = true;
  error = '';

  constructor(
    private userService: UserService,
    private authService: AuthService,
    private tts: TextToSpeechService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadEnrolledPaths();
    this.announcePageLoad();
  }

  announcePageLoad(): void {
    this.tts.speak('My learning paths page loaded. View your enrolled courses.', true);
  }

  loadEnrolledPaths(): void {
    const user = this.authService.currentUser();
    if (!user?.id) {
      this.router.navigate(['/login']);
      return;
    }

    this.loading = true;
    this.userService.getEnrolledPaths(user.id).subscribe({
      next: (paths) => {
        this.enrolledPaths = paths;
        this.loading = false;
        if (paths.length > 0) {
          this.tts.speak(`You are enrolled in ${paths.length} learning ${paths.length === 1 ? 'path' : 'paths'}`);
        }
      },
      error: (err) => {
        this.error = 'Failed to load your enrolled paths';
        this.loading = false;
        console.error('Error loading enrolled paths:', err);
      }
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
}
