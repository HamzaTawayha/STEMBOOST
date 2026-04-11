import { Component, computed, inject, effect, signal, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { LearningPathCardComponent } from '../../components/learning-path-card/learning-path-card.component';
import { LearningPath } from '../../services/learning-path.service';
import { TextToSpeechService } from '../../services/text-to-speech.service';
import { ConfirmModalComponent } from '../../components/confirm-modal-popup/confirm-modal.component';
import { LearningPathStateService } from '../../services/learning-path-state.service';

type Difficulty = 'all' | 'beginner' | 'medium' | 'advanced';

@Component({
  selector: 'app-all-paths',
  standalone: true,
  imports: [CommonModule, LearningPathCardComponent, ConfirmModalComponent],
  templateUrl: './all-paths.component.html',
  styleUrls: ['./all-paths.component.scss']
})
export class AllPathsComponent implements AfterViewInit {
  readonly tts = inject(TextToSpeechService);
  readonly router = inject(Router);
  readonly pathState = inject(LearningPathStateService);

  readonly userChangedFilter = signal(false);
  readonly showUnenrollModal = signal(false);
  readonly selectedPath = signal<LearningPath | null>(null);
  readonly selectedDifficulty = signal<Difficulty>('all');
  
  readonly filteredPaths = computed(() => {
    const difficulty = this.selectedDifficulty();
    if (difficulty === 'all') return this.pathState.pathsWithProgress();
    
    return this.pathState.pathsWithProgress().filter(
      p => p.path.difficultyLevel.toLowerCase() === difficulty
    );
  });

  private readonly announceFilterResultsEffect = effect(() => {
    if (!this.userChangedFilter() || this.pathState.loading()) return;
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
    this.pathState.loadAllData();
    this.tts.speak('navigated to view all learning paths page', true);
  }

  filterByDifficulty(difficulty: Difficulty): void {
    this.selectedDifficulty.set(difficulty);
    this.userChangedFilter.set(true);
  }

  onEnroll(path: LearningPath): void {
    this.pathState.enrollInPath(path.id);
    this.tts.speak(`Successfully enrolled in ${path.title}`, true);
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
    
    this.pathState.unenrollFromPath(path.id);
    this.tts.speak(`Unenrolled from ${path.title}`, true);
    
    this.showUnenrollModal.set(false);
    this.selectedPath.set(null);
  }

  onViewDetails(path: LearningPath): void {
    this.router.navigate(['/paths', path.id]);
  }
}
