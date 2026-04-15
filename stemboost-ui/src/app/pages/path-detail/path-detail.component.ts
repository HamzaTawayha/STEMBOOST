import { Component, HostListener, OnInit, signal, inject, DestroyRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { LearningPath, LearningPathService, Module } from '../../services/learning-path.service';
import { LearningPathProgress, LearningPathProgressService } from '../../services/learning-path-progress.service';
import { AuthService } from '../../services/auth.service';
import { TextToSpeechService } from '../../services/text-to-speech.service';
import { PdfViewerModalComponent } from '../../components/pdf-viewer-modal/pdf-viewer-modal.component';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { catchError, filter, finalize, map, of, switchMap, throwError } from 'rxjs';

@Component({
  selector: 'app-path-detail',
  standalone: true,
  imports: [CommonModule, PdfViewerModalComponent],
  templateUrl: './path-detail.component.html',
  styleUrls: ['./path-detail.component.scss']
})
export class PathDetailComponent implements OnInit {
  private readonly idleDelayMs = 20000;
  private readonly destroyRef = inject(DestroyRef);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly pathService = inject(LearningPathService);
  private readonly progressService = inject(LearningPathProgressService);
  private readonly authService = inject(AuthService);
  private readonly tts = inject(TextToSpeechService);

  readonly path = signal<LearningPath | null>(null);
  readonly progress = signal<LearningPathProgress | null>(null);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly user = this.authService.authenticatedUser;
  readonly showPdfViewer = signal(false);
  readonly selectedModule = signal<Module | null>(null);
  readonly showMentorPrompt = signal(false);

  private idleTimer: ReturnType<typeof setTimeout> | null = null;
  private hasShownIdlePrompt = false;

  ngOnInit(): void {
    this.scheduleIdlePrompt();

    const pathId = this.route.snapshot.paramMap.get('id');
    if (pathId) {
      this.loadPathDetails(pathId);
    }

    this.destroyRef.onDestroy(() => this.clearIdleTimer());
  }

  @HostListener('document:mousemove')
  @HostListener('document:keydown')
  @HostListener('document:click')
  @HostListener('document:scroll')
  @HostListener('document:touchstart')
  onUserActivity(): void {
    if (this.showMentorPrompt()) {
      this.showMentorPrompt.set(false);
      this.hasShownIdlePrompt = false;
    }

    if (!this.hasShownIdlePrompt) {
      this.scheduleIdlePrompt();
    }
  }

  loadPathDetails(pathId: string): void {
    this.loading.set(true);
    this.error.set('');

    this.pathService.getAllPaths().pipe(
      takeUntilDestroyed(this.destroyRef),
      map(paths => paths.find(p => String(p.id) === pathId)),
      catchError(() => {
        this.error.set('Failed to load learning path');
        this.tts.speak('Failed to load learning path', true);
        return of(null);
      }),
      finalize(() => this.loading.set(false))
    ).subscribe(path => {
      if (!path) {
        this.error.set('Learning path not found');
        return;
      }
      this.path.set(path);
      this.tts.speak(
        `Loaded ${path.title}. ${path.modules?.length || 0} modules available.`,
        true
      );
      this.loadProgress();
    })
  }

  loadProgress(): void {
    const path = this.path();
    if (!path) return;

    this.progressService.getProgressByUserAndPath(this.user().id, String(path.id))
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        catchError(err => {
          console.log('No progress found for this path, user may not be enrolled yet', err);
          return of(null);
        })
      )
      .subscribe(progress => {
        if (progress) {
          this.progress.set(progress);
          console.log('Progress loaded:', progress);
        } else {
          console.log('No progress available');
        }
      });
  }

  isModuleCompleted(moduleId: string): boolean {
    const prog = this.progress();
    return prog ? prog.completedModuleIds.includes(moduleId) : false;
  }

  isModuleLocked(module: Module): boolean {
    const currentPath = this.path();
    if (!currentPath?.modules) return false;

    const moduleIndex = currentPath.modules.findIndex(m => m.id === module.id);
    if (moduleIndex === 0) return false;

    const previousModule = currentPath.modules[moduleIndex - 1];
    return !this.isModuleCompleted(previousModule.id);
  }

  toggleModuleComplete(module: Module, event: Event): void {
    event.stopPropagation();

    const currentProgress = this.progress();
    if (!currentProgress) {
      this.tts.speak('Progress not loaded. Please refresh the page.', true);
      return;
    }

    const isCompleted = this.isModuleCompleted(module.id);
    const action = isCompleted ? 'uncompleteModule' : 'completeModule';

    this.progressService[action](currentProgress.id, module.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (updatedProgress) => {
          this.progress.set(updatedProgress);
          console.log('Progress updated:', updatedProgress);
          this.tts.speak(
            isCompleted
              ? `Unmarked ${module.title} as complete`
              : `Marked ${module.title} as complete`,
            true
          );
        },
        error: (err) => {
          console.error('Failed to update progress:', err);
          this.tts.speak('Failed to update progress', true);
        }
      });
  }

  onModuleClick(module: Module): void {
    if (this.isModuleLocked(module)) {
      this.tts.speak('This module is locked. Complete the previous module first.', true);
      return;
    }

    if (module.contentUrl) {
      this.openModuleContent(module);
    } else {
      this.tts.speak(`${module.title}. No content available yet.`, true);
    }
  }

  openModuleContent(module: Module): void {
    if (!module.contentUrl) return;

    if (module.contentType === 'PDF') {
      this.selectedModule.set(module);
      this.showPdfViewer.set(true);
      this.tts.speak(`Opening ${module.title} in PDF viewer`, true);
    } else if (module.contentType === 'VIDEO') {
      this.tts.speak(`Opening video for ${module.title}`, true);
      window.open(module.contentUrl, '_blank');
    } else {
      window.open(module.contentUrl, '_blank');
    }
  }

  closePdfViewer(): void {
    this.showPdfViewer.set(false);
    this.selectedModule.set(null);
  }

  openMentorChat(): void {
    this.showMentorPrompt.set(true);
    this.hasShownIdlePrompt = false;
    this.clearIdleTimer();
    this.tts.speak('Mentor chat is coming soon. Reach out to your mentor to discuss.', true);
  }

  dismissMentorPrompt(): void {
    this.showMentorPrompt.set(false);
    this.hasShownIdlePrompt = false;
    this.scheduleIdlePrompt();
  }

  getProgressPercentage(): number {
    const prog = this.progress();
    if (!prog || !prog.totalModules) return 0;
    return Math.round((prog.completedModuleIds.length / prog.totalModules) * 100);
  }

  getCompletedCount(): number {
    return this.progress()?.completedModuleIds.length || 0;
  }

  getTotalModules(): number {
    return this.path()?.modules?.length || 0;
  }

  goBack(): void {
    this.router.navigate(['/my-paths']);
  }

  announceModule(module: Module): void {
    const locked = this.isModuleLocked(module);
    const completed = this.isModuleCompleted(module.id);
    const status = locked ? 'Locked' : completed ? 'Completed' : 'Available';
    const content = module.contentUrl
      ? `Content: ${module.contentType}${module.pageRange ? ', pages ' + module.pageRange : ''}`
      : 'No content available';

    this.tts.speak(
      `Module ${module.orderIndex}: ${module.title}. ${status}. ${module.description}. ${content}`,
      false
    );
  }

  private scheduleIdlePrompt(): void {
    this.clearIdleTimer();

    this.idleTimer = setTimeout(() => {
      this.hasShownIdlePrompt = true;
      this.showMentorPrompt.set(true);
    }, this.idleDelayMs);
  }

  private clearIdleTimer(): void {
    if (this.idleTimer) {
      clearTimeout(this.idleTimer);
      this.idleTimer = null;
    }
  }
}
