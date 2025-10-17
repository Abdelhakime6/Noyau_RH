import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface UserProfile {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  fullName: string;
  profileTypeName: string;
  createdAt: string;
}

export interface UpdateProfileRequest {
  nom: string;
  prenom: string;
  email?: string; 
}

export interface ChangePasswordRequest {
  currentPassword: string;
  newPassword: string;
  confirmPassword: string;
}

export interface UserPreferences {
  language: string;
  timezone: string;
  dateFormat: string;
  notifications: {
    email: boolean;
    browser: boolean;
    mobile: boolean;
  };
  dashboard: {
    showWelcomeMessage: boolean;
    defaultView: string;
  };
}

@Injectable({
  providedIn: 'root'
})
export class SettingsService {
private readonly API_URL = 'http://localhost:8080/api/settings';
  constructor(private http: HttpClient) {}

  getUserProfile(): Observable<UserProfile> {
    return this.http.get<UserProfile>(`${this.API_URL}/profile`);
  }

  updateProfile(profile: UpdateProfileRequest): Observable<void> {
    return this.http.put<void>(`${this.API_URL}/profile`, profile);
  }

  changePassword(passwordData: ChangePasswordRequest): Observable<void> {
    return this.http.post<void>(`${this.API_URL}/change-password`, passwordData);
  }

  getUserPreferences(): UserPreferences {
    const stored = localStorage.getItem('user-preferences');
    return stored ? JSON.parse(stored) : this.getDefaultPreferences();
  }

  updateUserPreferences(preferences: UserPreferences): void {
    localStorage.setItem('user-preferences', JSON.stringify(preferences));
  }

  private getDefaultPreferences(): UserPreferences {
    return {
      language: 'en',
      timezone: Intl.DateTimeFormat().resolvedOptions().timeZone,
      dateFormat: 'DD/MM/YYYY',
      notifications: {
        email: true,
        browser: true,
        mobile: false
      },
      dashboard: {
        showWelcomeMessage: true,
        defaultView: 'overview'
      }
    };
  }

  getAvailableLanguages(): Array<{code: string, name: string}> {
    return [
      { code: 'en', name: 'English' },
      { code: 'fr', name: 'Français' },
      { code: 'ar', name: 'العربية' }
    ];
  }

  getAvailableDateFormats(): Array<{format: string, example: string}> {
    const today = new Date();
    return [
      { format: 'DD/MM/YYYY', example: today.toLocaleDateString('en-GB') },
      { format: 'MM/DD/YYYY', example: today.toLocaleDateString('en-US') },
      { format: 'YYYY-MM-DD', example: today.toISOString().split('T')[0] }
    ];
  }

  getAvailableTimezones(): Array<{value: string, label: string}> {
    return [
      { value: 'Africa/Casablanca', label: 'Casablanca (GMT+1)' },
      { value: 'Europe/Paris', label: 'Paris (GMT+1)' },
      { value: 'Europe/London', label: 'London (GMT+0)' },
      { value: 'America/New_York', label: 'New York (GMT-5)' },
      { value: 'Asia/Dubai', label: 'Dubai (GMT+4)' }
    ];
  }
}