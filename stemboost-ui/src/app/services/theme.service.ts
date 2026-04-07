import { Injectable, signal } from '@angular/core';

export type Theme = 'default' | 'high-contrast' | 'dark';

@Injectable({
  providedIn: 'root'
})
export class ThemeService {
  private readonly THEME_KEY = 'user-theme';
  currentTheme = signal<Theme>('default');

  constructor() {
    this.loadTheme();
  }

  setTheme(theme: Theme): void {
    this.currentTheme.set(theme);
    document.body.setAttribute('data-theme', theme);
    localStorage.setItem(this.THEME_KEY, theme);
  }

  toggleHighContrast(): void {
    const newTheme = this.currentTheme() === 'high-contrast' ? 'default' : 'high-contrast';
    this.setTheme(newTheme);
  }

  toggleDarkMode(): void {
    const newTheme = this.currentTheme() === 'dark' ? 'default' : 'dark';
    this.setTheme(newTheme);
  }

  private loadTheme(): void {
    const savedTheme = localStorage.getItem(this.THEME_KEY) as Theme;
    if (savedTheme) {
      this.setTheme(savedTheme);
    }
  }
}
