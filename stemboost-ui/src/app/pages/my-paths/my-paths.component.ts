import { AfterViewInit, Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { LearningPathCardComponent } from '../../components/learning-path-card/learning-path-card.component';
import { ConfirmModalComponent } from '../../components/confirm-modal-popup/confirm-modal.component';
import { LearningPath } from '../../services/learning-path.service';
import { TextToSpeechService } from '../../services/text-to-speech.service';
import { LearningPathProgress } from '../../services/learning-path-progress.service';
import { LearningPathStateService } from '../../services/learning-path-state.service';

@Component({
  selector: 'app-my-paths',
  standalone: true,
  imports: [CommonModule, LearningPathCardComponent, ConfirmModalComponent],
  templateUrl: './my-paths.component.html',
  styleUrls: ['./my-paths.component.scss']
})
export class MyPathsComponent implements AfterViewInit {
  private readonly tts = inject(TextToSpeechService);
  private readonly router = inject(Router);
  readonly pathState = inject(LearningPathStateService);

  readonly showUnenrollModal = signal(false);
  readonly selectedPath = signal<LearningPath | null>(null);
  readonly hasPaths = computed(() => this.pathState.enrolledPaths().length > 0);

  ngAfterViewInit(): void {
    this.pathState.loadAllData();
    this.announcePageLoad();
  }

  announcePageLoad(): void {
    const count = this.pathState.enrolledPaths().length;
    this.tts.speak(
      `My learning paths page loaded. You are enrolled in ${count} learning ${count === 1 ? 'path' : 'paths'}.`,
      true
    );
  }

  getProgress(pathId: string): LearningPathProgress | undefined {
    return this.pathState.getProgress(pathId);
  }

  openUnenrollModal(path: LearningPath): void {
    this.selectedPath.set(path);
    this.showUnenrollModal.set(true);
    this.tts.speak(`Are you sure you want to unenroll from ${path.title}?`, true);
  }

  cancelUnenroll(): void {
    this.showUnenrollModal.set(false);
    this.selectedPath.set(null);
  }

  confirmUnenroll(): void {
    const path = this.selectedPath();
    if (!path) return;

    this.pathState.unenrollFromPath(path.id);
    this.tts.speak(`Unenrolled from ${path.title}`, true);
    
    this.showUnenrollModal.set(false);
    this.selectedPath.set(null);
  }

  onViewDetails(path: LearningPath): void {
    this.router.navigate(['/paths', path.id]);
  }

  browseAllPaths(): void {
    this.router.navigate(['/paths']);
  }
}
