import { Component, Output, EventEmitter, signal, computed, inject, effect, input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TextToSpeechService } from '../../services/text-to-speech.service';
import { Module } from '../../services/learning-path.service';
import * as pdfjsLib from 'pdfjs-dist';

@Component({
  selector: 'app-pdf-viewer-modal',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './pdf-viewer-modal.component.html',
  styleUrls: ['./pdf-viewer-modal.component.scss']
})
export class PdfViewerModalComponent {
  private readonly tts = inject(TextToSpeechService);

  readonly isOpen = input(false);
  readonly module = input<Module | null>(null);
  @Output() close = new EventEmitter<void>();

  readonly currentPage = signal(1);
  readonly totalPages = signal(0);
  readonly scale = signal(1.0);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly pageText = signal('');
  readonly isReading = signal(false);
  readonly pdfUrl = computed(() => this.module()?.contentUrl ?? null);
  readonly parsedPageRange = computed(() => {
    const range = this.module()?.pageRange;
    if (!range) return { start: 1, end: null };

    // Normalize different dash types to "-"
    const normalized = range.replace(/[–—]/g, '-');

    const [startStr, endStr] = normalized.split('-').map(s => s.trim());

    const start = Number(startStr);
    const end = Number(endStr);

    return {
      start: isNaN(start) ? 1 : start,
      end: isNaN(end) ? null : end
    };
  });
  readonly pageBounds = computed(() => {
    const total = this.totalPages();
    const { start, end } = this.parsedPageRange();

    if (!total) return { start: 1, end: 1 };

    const safeStart = this.clamp(start, 1, total);
    const safeEnd = this.clamp(end ?? total, safeStart, total);

    return { start: safeStart, end: safeEnd };
  });

  private readonly openEffect = effect(() => {
    if (this.isOpen() && this.pdfUrl()) {
      this.loadPDF();
    }
  });

  readonly scaleToPercentage = computed(() => {
    const roundedScale = Math.round(this.scale() * 100);
    return `${roundedScale}`;
  });


  private pdfDoc: any = null;
  private renderTask: any = null;


  async loadPDF(): Promise<void> {
    this.loading.set(true);
    this.error.set('');

    try {
      pdfjsLib.GlobalWorkerOptions.workerSrc = '/assets/pdf.worker.min.mjs';
      const pdfUrl = this.pdfUrl()!;
      const loadingTask = pdfjsLib.getDocument(pdfUrl);
      this.pdfDoc = await loadingTask.promise;

      this.totalPages.set(this.pdfDoc.numPages);
      const startPage = this.pageBounds().start;
      this.currentPage.set(startPage);

      requestAnimationFrame(() => {
        this.renderPage(this.currentPage());
      });
      this.loading.set(false);

      this.tts.speak(
        `PDF loaded. ${this.totalPages()} pages. Currently on page ${this.currentPage()}`,
        true
      );
    } catch (err: any) {
      console.error('Error loading PDF:', err);
      this.error.set('Failed to load PDF. Please try again.');
      this.loading.set(false);
    }
  }

  async renderPage(pageNum: number): Promise<void> {
    if (!this.pdfDoc) return;

    try {
      if (this.renderTask) {
        this.renderTask.cancel();
      }

      const page = await this.pdfDoc.getPage(pageNum);
      const canvas = document.getElementById('pdf-canvas') as HTMLCanvasElement;

      if (!canvas) return;

      const context = canvas.getContext('2d');
      if (!context) return;

      const viewport = page.getViewport({ scale: this.scale() });

      canvas.height = viewport.height;
      canvas.width = viewport.width;

      const renderContext = {
        canvasContext: context,
        viewport: viewport
      };

      this.renderTask = page.render(renderContext);
      await this.renderTask.promise;
      this.renderTask = null;

      await this.extractPageText(page);
    } catch (err: any) {
      if (err.name !== 'RenderingCancelledException') {
        console.error('Error rendering page:', err);
      }
    }
  }

  async extractPageText(page: any): Promise<void> {
    try {
      const textContent = await page.getTextContent();
      const text = textContent.items
        .map((item: any) => item.str)
        .join(' ');
      this.pageText.set(text);
    } catch (err) {
      console.error('Error extracting text:', err);
      this.pageText.set('');
    }
  }

  async nextPage(): Promise<void> {
    if (this.currentPage() < this.pageBounds().end) {
      const newPage = this.currentPage() + 1;
      this.currentPage.set(newPage);
      await this.renderPage(newPage);
      if (newPage === this.pageBounds().end) {
        this.tts.speak('You have reached the end of this module', true);
      } else {
        this.tts.speak(`Page ${newPage}`, true);
      }
    }
  }

  async previousPage(): Promise<void> {
    if (this.currentPage() > 1) {
      const newPage = this.currentPage() - 1;
      this.currentPage.set(newPage);
      await this.renderPage(newPage);
      this.tts.speak(`Page ${newPage}`, true);
    }
  }

  async goToPage(page: number): Promise<void> {
    if (page >= 1 && page <= this.pageBounds().end) {
      this.currentPage.set(page);
      await this.renderPage(page);
      this.tts.speak(`Navigated to page ${page}`, true);
    }
  }

  zoomIn(): void {
    const newScale = Math.min(this.scale() + 0.25, 3.0);
    this.scale.set(newScale);
    this.renderPage(this.currentPage());
    this.tts.speak(`Zoomed in to ${Math.round(newScale * 100)}%`, true);
  }

  zoomOut(): void {
    const newScale = Math.max(this.scale() - 0.25, 0.5);
    this.scale.set(newScale);
    this.renderPage(this.currentPage());
    this.tts.speak(`Zoomed out to ${Math.round(newScale * 100)}%`, true);
  }

  resetZoom(): void {
    this.scale.set(1.0);
    this.renderPage(this.currentPage());
    this.tts.speak('Zoom reset to 100%', true);
  }

  readCurrentPage(): void {
    if (this.isReading()) {
      this.tts.cancel();
      this.isReading.set(false);
      this.tts.speak('Stopped reading', true);
    } else {
      const text = this.pageText();
      if (text) {
        this.isReading.set(true);
        this.tts.speakFree(text, false);

        setTimeout(() => {
          this.isReading.set(false);
        }, text.length * 50);
      } else {
        this.tts.speakFree('No text available on this page', true);
      }
    }
  }

  onClose(): void {
    this.tts.cancel();
    this.isReading.set(false);
    this.close.emit();
  }

  onKeydown(event: KeyboardEvent): void {
    if (!this.isOpen()) return;

    switch (event.key) {
      case 'ArrowRight':
      case 'PageDown':
        event.preventDefault();
        this.nextPage();
        break;
      case 'ArrowLeft':
      case 'PageUp':
        event.preventDefault();
        this.previousPage();
        break;
      case 'Escape':
        event.preventDefault();
        this.onClose();
        break;
      case '+':
      case '=':
        event.preventDefault();
        this.zoomIn();
        break;
      case '-':
        event.preventDefault();
        this.zoomOut();
        break;
      case '0':
        event.preventDefault();
        this.resetZoom();
        break;
      case 'r':
      case 'R':
        event.preventDefault();
        this.readCurrentPage();
        break;
    }
  }

  private clamp(value: number, min: number, max: number): number {
    return Math.min(Math.max(value, min), max);
  }
}
