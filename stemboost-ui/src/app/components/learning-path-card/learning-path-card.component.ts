import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TextToSpeechService } from '../../services/text-to-speech.service';
import { LearningPath } from '../../services/learning-path.service';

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
  @Output() enroll = new EventEmitter<LearningPath>();
  @Output() unenroll = new EventEmitter<LearningPath>();
  @Output() viewDetails = new EventEmitter<LearningPath>();

  constructor(private tts: TextToSpeechService) {}

  onHover(): void {
    const text = `${this.path.title}. ${this.path.description}. 
                  Difficulty: ${this.path.difficultyLevel}. 
                  Duration: ${this.path.estimatedDurationHours} hours.`;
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
    const detailedText = `
      ${this.path.title}. 
      ${this.path.description}. 
      Difficulty level: ${this.path.difficultyLevel}. 
      Estimated duration: ${this.path.estimatedDurationHours} hours.
      ${this.path.skills.length > 0 ? 'Skills covered: ' + this.path.skills.join(', ') : ''}
    `;
    this.tts.speak(detailedText, true);
  }

  getDifficultyClass(): string {
    const level = this.path.difficultyLevel?.toLowerCase();
    if (level === 'beginner') return 'difficulty-beginner';
    if (level === 'intermediate') return 'difficulty-intermediate';
    if (level === 'advanced') return 'difficulty-advanced';
    return '';
  }
}
