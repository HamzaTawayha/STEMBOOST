import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TextToSpeechService } from '../../services/text-to-speech.service';
import { LearningPath } from '../../services/learning-path.service';
import { LearningPathProgress, LearningPathProgressService } from '../../services/learning-path-progress.service';

@Component({
  selector: 'app-learning-path-card',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './learning-path-card.component.html',
  styleUrls: ['./learning-path-card.component.scss']
})
export class LearningPathCardComponent {
  @Input() path!: LearningPath;
  @Input() enrolled = false;
  @Input() progress?: LearningPathProgress;
  @Output() enroll = new EventEmitter<LearningPath>();
  @Output() unenroll = new EventEmitter<LearningPath>();
  @Output() viewDetails = new EventEmitter<LearningPath>();

  constructor(
    private tts: TextToSpeechService,
    private progressService: LearningPathProgressService
  ) {}

  onHover(): void {
    const moduleCount = this.path.modules?.length || 0;
    const progressText = this.progress 
      ? `Progress: ${this.getProgressPercentage()}% complete. ` 
      : '';
    const text = `${this.path.title}. ${this.path.description}. 
                  Difficulty: ${this.path.difficultyLevel}. 
                  Duration: ${this.path.estimatedDurationHours} hours. 
                  ${moduleCount} modules. ${progressText}`;
    this.tts.speak(text);
  }

  onClick(): void {
    this.tts.speak(`Selected ${this.path.title}`, true);
    this.viewDetails.emit(this.path);
  }

  onEnroll(event: Event): void {
    event.stopPropagation();
    this.tts.speak(`Enrolling in ${this.path.title}`, true);
    this.enroll.emit(this.path);
  }

  onUnenroll(event: Event): void {
    event.stopPropagation();
    this.tts.speak(`Unenrolling from ${this.path.title}`, true);
    this.unenroll.emit(this.path);
  }

  readAloud(event: Event): void {
    event.stopPropagation();
    const moduleCount = this.path.modules?.length || 0;
    const prereqs = this.path.prerequisites?.length > 0 
      ? `Prerequisites: ${this.path.prerequisites.join(', ')}. ` 
      : '';
    const progressText = this.progress 
      ? `You have completed ${this.progress.completedModuleIds.length} of ${this.progress.totalModules} modules. ` 
      : '';
    const detailedText = `
      ${this.path.title}. 
      ${this.path.description}. 
      Difficulty level: ${this.path.difficultyLevel}. 
      Estimated duration: ${this.path.estimatedDurationHours} hours over ${this.path.durationWeeks || 'several'} weeks.
      ${moduleCount} modules. ${prereqs}
      ${this.path.skills.length > 0 ? 'Skills covered: ' + this.path.skills.join(', ') + '. ' : ''}
      ${progressText}
    `;
    this.tts.speak(detailedText, true);
  }

  getDifficultyClass(): string {
    const level = this.path.difficultyLevel?.toLowerCase();
    if (level === 'beginner') return 'difficulty-beginner';
    if (level === 'intermediate' || level === 'medium') return 'difficulty-intermediate';
    if (level === 'advanced') return 'difficulty-advanced';
    return '';
  }

  getProgressPercentage(): number {
    if (!this.progress) return 0;
    return Math.round(this.progressService.getProgressPercentage(this.progress));
  }

  getModuleCount(): number {
    return this.path.modules?.length || 0;
  }
}
