import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

export interface ThemeColors {
  primaryColor: string;
  primaryDark: string;
  primaryLight: string;
  secondaryColor: string;
  accentColor: string;
  successColor: string;
  warningColor: string;
  dangerColor: string;
  infoColor: string;
}

export interface Theme {
  name: string;
  isDark: boolean;
  colors: ThemeColors;
  bgColor: string;
  surfaceColor: string;
  borderColor: string;
  textPrimary: string;
  textSecondary: string;
  textMuted: string;
}

@Injectable({
  providedIn: 'root'
})
export class ThemeService {
  private readonly STORAGE_KEY = 'user-theme-preferences';
  
  // Blue-Orange theme as default
  private defaultLightTheme: Theme = {
    name: 'blue-orange-light',
    isDark: false,
    colors: {
      primaryColor: '#7289AF',       // Steel Blue
      primaryDark: '#3d5475ff',        // Darker Steel Blue
      primaryLight: '#8fa3c7',       // Lighter Steel Blue
      secondaryColor: '#E29D59',     // Golden Orange
      accentColor: '#E29D59',        // Golden Orange
      successColor: '#5cb85c',
      warningColor: '#f0ad4e',
      dangerColor: '#d9534f',
      infoColor: '#5bc0de'
    },
    bgColor: '#f8f9fa',
    surfaceColor: '#ffffff',
    borderColor: '#dee2e6',
    textPrimary: '#212529',
    textSecondary: '#6c757d',
    textMuted: '#868e96'
  };

  // Improved dark theme with better contrast and less harsh colors
  private defaultDarkTheme: Theme = {
    name: 'blue-orange-dark',
    isDark: true,
    colors: {
      primaryColor: '#7289AF',       // Steel Blue (same as light)
      primaryDark: '#5a6f8c',        // Darker Steel Blue
      primaryLight: '#8fa3c7',       // Lighter Steel Blue
      secondaryColor: '#E29D59',     // Golden Orange (same as light)
      accentColor: '#E29D59',        // Golden Orange
      successColor: '#28a745',
      warningColor: '#ffc107',
      dangerColor: '#dc3545',
      infoColor: '#17a2b8'
    },
    bgColor: '#1e1e1e',             // Softer dark background
    surfaceColor: '#2d2d2d',        // Lighter surface for better contrast
    borderColor: '#404040',         // Subtle borders
    textPrimary: '#f8f9fa',         // Softer white
    textSecondary: '#adb5bd',       // Better contrast secondary text
    textMuted: '#9ca3af'            // Improved muted text
  };

  private currentThemeSubject = new BehaviorSubject<Theme>(this.defaultLightTheme);
  public currentTheme$ = this.currentThemeSubject.asObservable();

  constructor() {
    // Apply default theme first, then try to load saved theme
    this.applyTheme(this.defaultLightTheme);
    this.loadSavedTheme();
  }

  private loadSavedTheme(): void {
    try {
      const saved = localStorage.getItem(this.STORAGE_KEY);
      if (saved) {
        const savedTheme = JSON.parse(saved);
        // Validate the saved theme structure
        if (this.isValidTheme(savedTheme)) {
          this.applyTheme(savedTheme);
        } else {
          console.warn('Invalid saved theme, using default');
          this.resetToDefault();
        }
      }
    } catch (e) {
      console.error('Error loading saved theme:', e);
      this.resetToDefault();
    }
  }

  private isValidTheme(theme: any): boolean {
    return theme && 
           typeof theme.name === 'string' &&
           typeof theme.isDark === 'boolean' &&
           theme.colors &&
           typeof theme.colors.primaryColor === 'string' &&
           typeof theme.bgColor === 'string' &&
           typeof theme.surfaceColor === 'string';
  }

  getCurrentTheme(): Theme {
    return this.currentThemeSubject.value;
  }

  toggleDarkMode(): void {
    const currentTheme = this.getCurrentTheme();
    const newTheme = currentTheme.isDark ? 
      { ...this.defaultLightTheme, colors: { ...currentTheme.colors } } :
      { ...this.defaultDarkTheme, colors: { ...currentTheme.colors } };
    
    this.applyTheme(newTheme);
  }

  updateColors(colors: Partial<ThemeColors>): void {
    const currentTheme = this.getCurrentTheme();
    const updatedTheme = {
      ...currentTheme,
      colors: { ...currentTheme.colors, ...colors }
    };
    this.applyTheme(updatedTheme);
  }

  resetToDefault(): void {
    const currentTheme = this.getCurrentTheme();
    const defaultTheme = currentTheme.isDark ? this.defaultDarkTheme : this.defaultLightTheme;
    this.applyTheme(defaultTheme);
  }

  private applyTheme(theme: Theme): void {
    const root = document.documentElement;
    
    // Apply CSS custom properties
    root.style.setProperty('--primary-color', theme.colors.primaryColor);
    root.style.setProperty('--primary-dark', theme.colors.primaryDark);
    root.style.setProperty('--primary-light', theme.colors.primaryLight);
    root.style.setProperty('--secondary-color', theme.colors.secondaryColor);
    root.style.setProperty('--accent-color', theme.colors.accentColor);
    root.style.setProperty('--success-color', theme.colors.successColor);
    root.style.setProperty('--warning-color', theme.colors.warningColor);
    root.style.setProperty('--danger-color', theme.colors.dangerColor);
    root.style.setProperty('--info-color', theme.colors.infoColor);

    // Background and surface
    root.style.setProperty('--bg-color', theme.bgColor);
    root.style.setProperty('--surface-color', theme.surfaceColor);
    root.style.setProperty('--border-color', theme.borderColor);

    // Text colors
    root.style.setProperty('--text-primary', theme.textPrimary);
    root.style.setProperty('--text-secondary', theme.textSecondary);
    root.style.setProperty('--text-muted', theme.textMuted);

    // Update body classes
    document.body.classList.remove('light-theme', 'dark-theme');
    document.body.classList.add(theme.isDark ? 'dark-theme' : 'light-theme');

    // Update subject and save
    this.currentThemeSubject.next(theme);
    
    try {
      localStorage.setItem(this.STORAGE_KEY, JSON.stringify(theme));
    } catch (e) {
      console.error('Error saving theme:', e);
    }
  }

  getColorPresets(): Array<{name: string, colors: Partial<ThemeColors>}> {
    return [
      {
        name: 'Blue Orange (Default)',
        colors: {
          primaryColor: '#7289AF',
          primaryDark: '#5a6f8c',
          primaryLight: '#8fa3c7',
          secondaryColor: '#E29D59',
          accentColor: '#E29D59'
        }
      },
      {
        name: 'Purple Elegance',
        colors: {
          primaryColor: '#714b67',
          primaryDark: '#5d3c56',
          primaryLight: '#8b5a7f',
          secondaryColor: '#a67c8a',
          accentColor: '#c49ba0'
        }
      },
      {
        name: 'Ocean Blue',
        colors: {
          primaryColor: '#2c5aa0',
          primaryDark: '#1e4080',
          primaryLight: '#4a7bc8',
          secondaryColor: '#3498db',
          accentColor: '#5dade2'
        }
      },
      {
        name: 'Forest Green',
        colors: {
          primaryColor: '#2d5a27',
          primaryDark: '#1e3d1a',
          primaryLight: '#4a7c43',
          secondaryColor: '#27ae60',
          accentColor: '#58d68d'
        }
      },
      {
        name: 'Sunset Orange',
        colors: {
          primaryColor: '#d2691e',
          primaryDark: '#b85a1a',
          primaryLight: '#e8834f',
          secondaryColor: '#f39c12',
          accentColor: '#f8c471'
        }
      },
      {
        name: 'Royal Purple',
        colors: {
          primaryColor: '#663399',
          primaryDark: '#4d2673',
          primaryLight: '#8052b3',
          secondaryColor: '#9b59b6',
          accentColor: '#bb8fce'
        }
      }
    ];
  }
}