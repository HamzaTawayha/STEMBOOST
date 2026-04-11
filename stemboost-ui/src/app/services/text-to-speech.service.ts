import { Injectable, signal, computed } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class TextToSpeechService {
  private synth = window.speechSynthesis;

  readonly enabled = signal(false);
  readonly rate = signal(1.0);
  readonly pitch = signal(1.0);
  readonly volume = signal(1.0);

  private currentUtterance: SpeechSynthesisUtterance | null = null;

  readonly isSpeaking = signal(false);
  readonly isPaused = signal(false);

  enable(): void {
    this.enabled.set(true);
  }

  disable(): void {
    this.enabled.set(false);
    this.stop();
  }

  cancel(): void {
    this.stop();
  }

  asyncSpeak(text: string, interrupt = true): Promise<void> {
    return new Promise((resolve, reject) => {
      const utterance = new SpeechSynthesisUtterance(text);

      utterance.onend = () => resolve();
      utterance.onerror = () => reject();

      speechSynthesis.speak(utterance);
    });
  }

  speakFree(text: string, interrupt = false): void {
    if (interrupt) {
      this.stop();
    }

    const utterance = new SpeechSynthesisUtterance(text);

    utterance.rate = this.rate();
    utterance.pitch = this.pitch();
    utterance.volume = this.volume();

    this.currentUtterance = utterance;

    this.synth.speak(utterance);
  }

  speak(text: string, interrupt = false): void {
    if (!this.enabled() || !text) return;
    this.speakFree(text, interrupt);
  }

  stop(): void {
    this.synth.cancel();
    this.currentUtterance = null;
    this.isSpeaking.set(false);
  }

  pause(): void {
    if (this.synth.speaking) {
      this.synth.pause();
      this.isPaused.set(true);
    }
  }

  resume(): void {
    if (this.synth.paused) {
      this.synth.resume();
      this.isPaused.set(false);
    }
  }

  setRate(rate: number): void {
    this.rate.set(Math.max(0.1, Math.min(10, rate)));
  }

  setPitch(pitch: number): void {
    this.pitch.set(Math.max(0, Math.min(2, pitch)));
  }

  setVolume(volume: number): void {
    this.volume.set(Math.max(0, Math.min(1, volume)));
  }

  getVoices(): SpeechSynthesisVoice[] {
    return this.synth.getVoices();
  }

  canSpeak = computed(() => this.enabled());
}