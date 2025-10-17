import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule,FormsModule, FormBuilder, FormGroup, Validators, AbstractControl, ValidationErrors } from '@angular/forms';
import { Subject, takeUntil } from 'rxjs';
import { ThemeService, Theme } from '../../../core/service/theme-service';
import { SettingsService, UserProfile, ChangePasswordRequest, UserPreferences } from '../../../core/service/settings-service';
import { AuthService } from '../../../core/service/auth-service';
import { TranslationService } from '../../../core/service/translation-service';
import { AuditService, AuditLog, AuditLogFilter } from '../../../core/service/log-service';
import { TranslatePipe } from '../../../core/pipes/translate.pipe';

interface ColorPreset {
  name: string;
  primaryColor: string;
  secondaryColor: string;
}

interface TimezoneOption {
  value: string;
  label: string;
}

interface DateFormatOption {
  format: string;
  example: string;
}

interface AuditActionOption {
  value: string;
  label: string;
}

interface TabOption {
  id: string;
  labelKey: string;
  icon: string;
}

@Component({
  selector: 'app-settings',
  standalone: true,
  templateUrl: './settings.html',
  styleUrls: ['./settings.scss'],
  imports: [CommonModule, ReactiveFormsModule, TranslatePipe, FormsModule] 
})
export class SettingsComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();
  
  activeTab: string = 'profile';
  currentTheme!: Theme;
  userProfile!: UserProfile;
  userPreferences!: UserPreferences;
  auditLogs: AuditLog[] = [];
  
  profileForm!: FormGroup;
  passwordForm!: FormGroup;
  auditFilterForm!: FormGroup;
  showPasswordForm: boolean = false;
  
  loading: boolean = false;
  auditLoading: boolean = false;
  downloadingAudit: boolean = false;

  selectedLanguage: string = 'en';
  
  tabs: TabOption[] = [
    { id: 'profile', labelKey: 'settings.profile', icon: 'fas fa-user' },
    { id: 'appearance', labelKey: 'settings.appearance', icon: 'fas fa-palette' },
    { id: 'preferences', labelKey: 'settings.preferences', icon: 'fas fa-globe' },
    { id: 'security', labelKey: 'settings.security', icon: 'fas fa-shield-alt' },
    { id: 'audit', labelKey: 'audit.title', icon: 'fas fa-clipboard-list' }
  ];

  colorPresets: ColorPreset[] = [];

  availableTimezones: TimezoneOption[] = [];
  availableDateFormats: DateFormatOption[] = [];

  auditActions: AuditActionOption[] = [
    { value: '', label: 'All Actions' },
    { value: 'LOGIN', label: 'Login' },
    { value: 'LOGOUT', label: 'Logout' },
    { value: 'CREATE', label: 'Create' },
    { value: 'UPDATE', label: 'Update' },
    { value: 'DELETE', label: 'Delete' },
    { value: 'VIEW', label: 'View' }
  ];

  constructor(
    private fb: FormBuilder,
    private themeService: ThemeService,
    private settingsService: SettingsService,
    private authService: AuthService,
    private translationService: TranslationService,
    private auditService: AuditService
  ) {
    this.initializeForms();
  }

  ngOnInit(): void {
    this.colorPresets = this.themeService.getColorPresets().map(preset => ({
      name: preset.name,
      primaryColor: preset.colors.primaryColor || '#7289AF',
      secondaryColor: preset.colors.secondaryColor || preset.colors.primaryColor || '#E29D59'
      

    })
     

  );
    
    this.loadData();
    this.subscribeToTheme();
     this.selectedLanguage = this.getCurrentLanguage();
    if (this.hasAuthority('ADMIN')) {
      this.loadAuditLogs();
    }
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private initializeForms(): void {
    this.profileForm = this.fb.group({
      nom: ['', [Validators.required]],
      prenom: ['', [Validators.required]],
      email: ['', [Validators.required, Validators.email]]
    });

    this.passwordForm = this.fb.group({
      currentPassword: ['', [Validators.required]],
      newPassword: ['', [Validators.required, Validators.minLength(8)]],
      confirmPassword: ['', [Validators.required]]
    }, { validators: this.passwordMatchValidator });

    this.auditFilterForm = this.fb.group({
      startDate: [''],
      endDate: [''],
      username: [''],
      action: ['']
    });
  }

  private passwordMatchValidator = (form: AbstractControl): ValidationErrors | null => {
    const newPassword = form.get('newPassword')?.value;
    const confirmPassword = form.get('confirmPassword')?.value;
    return newPassword && confirmPassword && newPassword !== confirmPassword 
      ? { passwordMismatch: true } : null;
  }

  private loadData(): void {
    this.loading = true;
    
    this.availableTimezones = this.settingsService.getAvailableTimezones();
    this.availableDateFormats = this.settingsService.getAvailableDateFormats();
    
    this.settingsService.getUserProfile()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (profile: UserProfile) => {
          this.userProfile = profile;
          this.profileForm.patchValue({
            nom: profile.nom,
            prenom: profile.prenom,
            email: profile.email
          });
          this.loading = false;
        },
        error: (error: any) => {
          console.error('Error loading profile:', error);
          this.loading = false;
        }
      });

    this.userPreferences = this.settingsService.getUserPreferences();
  }

  private subscribeToTheme(): void {
    this.themeService.currentTheme$
      .pipe(takeUntil(this.destroy$))
      .subscribe((theme: Theme) => {
        this.currentTheme = theme;
      });
  }

  loadAuditLogs(): void {
    this.auditLoading = true;
    
    const filter: AuditLogFilter = this.auditFilterForm.value;
    
    this.auditService.getAuditLogs(filter)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (logs: AuditLog[]) => {
          this.auditLogs = logs;
          this.auditLoading = false;
        },
        error: (error: any) => {
          console.error('Error loading audit logs:', error);
          this.auditLoading = false;
          this.showErrorMessage(this.translationService.translate('audit.loadError'));
        }
      });
  }

  filterAuditLogs(): void {
    this.loadAuditLogs();
  }

  clearAuditFilter(): void {
    this.auditFilterForm.reset();
    this.loadAuditLogs();
  }

  downloadAuditLogs(): void {
    this.downloadingAudit = true;
    
    try {
      this.auditService.downloadAuditFile();
      this.showSuccessMessage(this.translationService.translate('audit.downloadSuccess'));
    } catch (error) {
      console.error('Error downloading audit logs:', error);
      this.showErrorMessage(this.translationService.translate('audit.downloadError'));
    } finally {
      this.downloadingAudit = false;
    }
  }

ChangeLanguage(lang: string): void {
  console.log('=== TEST LANGUAGE CHANGE ===');
  console.log('Attempting to change to:', lang);
  console.log('Current language before change:', this.getCurrentLanguage());
  
  this.translationService.setLanguage(lang);
  this.selectedLanguage = lang;
  
  console.log('Current language after change:', this.getCurrentLanguage());
  console.log('Selected language property:', this.selectedLanguage);
  console.log('=== END TEST ===');
}

onLanguageSelectChange(event: Event): void {
  console.log('=== SELECT CHANGE EVENT ===');
  console.log('Event:', event);
  
  const target = event.target as HTMLSelectElement;
  const selectedValue = target.value;
  
  console.log('Selected value from select:', selectedValue);
  
  if (selectedValue) {
    this.ChangeLanguage(selectedValue);
  }
}


  getCurrentLanguage(): string {
    return this.translationService.getCurrentLanguage();
  }

  getAvailableLanguages(): Array<{code: string, name: string,flag: string}> {
    return this.translationService.getAvailableLanguages();
  }

  setActiveTab(tabId: string): void {
    this.activeTab = tabId;
    
    if (tabId === 'audit' && this.hasAuthority('ADMIN') && this.auditLogs.length === 0) {
      this.loadAuditLogs();
    }
  }

  updateProfile(): void {
    if (this.profileForm.valid) {
      this.loading = true;
      const profileData = this.profileForm.value;
      
      this.settingsService.updateProfile(profileData)
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          next: () => {
            this.loading = false;
            this.showSuccessMessage(this.translationService.translate('profile.updateSuccess'));
          },
          error: (error: any) => {
            console.error('Error updating profile:', error);
            this.loading = false;
            this.showErrorMessage(this.translationService.translate('profile.updateError'));
          }
        });
    }
  }

  togglePasswordForm(): void {
    this.showPasswordForm = !this.showPasswordForm;
    if (!this.showPasswordForm) {
      this.passwordForm.reset();
    }
  }



























  changePassword(): void {
    if (this.passwordForm.valid) {
      this.loading = true;
      const passwordData: ChangePasswordRequest = this.passwordForm.value;
      
      this.settingsService.changePassword(passwordData)
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          next: () => {
            this.loading = false;
            this.showPasswordForm = false;
            this.passwordForm.reset();
            this.showSuccessMessage(this.translationService.translate('alert.success'));
          },
          error: (error: any) => {
            console.error('Error changing password:', error);
            this.loading = false;
            this.showErrorMessage(this.translationService.translate('password.changeError'));
          }
        });
    }
  }

  toggleDarkMode(): void {
    this.themeService.toggleDarkMode();
  }

  applyColorPreset(preset: ColorPreset): void {
    this.themeService.updateColors({
      primaryColor: preset.primaryColor,
      primaryDark: this.adjustColorBrightness(preset.primaryColor, -20),
      primaryLight: this.adjustColorBrightness(preset.primaryColor, 20),
      secondaryColor: preset.secondaryColor,
      accentColor: preset.secondaryColor 
    });
  }

  updateCustomColor(colorType: string, value: string): void {
    const updates: Record<string, string> = {};
    updates[colorType] = value;
    
    if (colorType === 'primaryColor') {
      updates['primaryDark'] = this.adjustColorBrightness(value, -20);
      updates['primaryLight'] = this.adjustColorBrightness(value, 20);
    }
    
    this.themeService.updateColors(updates);
  }

  resetTheme(): void {
    this.themeService.resetToDefault();
  }

  private adjustColorBrightness(color: string, percent: number): string {
    const num = parseInt(color.replace("#", ""), 16);
    const amt = Math.round(2.55 * percent);
    const R = (num >> 16) + amt;
    const G = (num >> 8 & 0x00FF) + amt;
    const B = (num & 0x0000FF) + amt;
    return "#" + (0x1000000 + (R < 255 ? R < 1 ? 0 : R : 255) * 0x10000 + 
                  (G < 255 ? G < 1 ? 0 : G : 255) * 0x100 + 
                  (B < 255 ? B < 1 ? 0 : B : 255)).toString(16).slice(1);
  }

  // Preferences Management
  updateNotificationPreference(type: string, value: boolean): void {
    if (this.userPreferences && this.userPreferences.notifications) {
      this.userPreferences.notifications = {
        ...this.userPreferences.notifications,
        [type]: value
      };
      this.settingsService.updateUserPreferences(this.userPreferences);
    }
  }

  updateGeneralPreference(field: string, value: any): void {
    if (this.userPreferences) {
      (this.userPreferences as any)[field] = value;
      this.settingsService.updateUserPreferences(this.userPreferences);
    }
  }

  // Utility Methods
  hasAuthority(authority: string): boolean {
    return this.authService.hasAuthority(authority);
  }

  canEditEmail(): boolean {
    return this.hasAuthority('ADMIN');
  }

  canViewAudit(): boolean {
    return this.hasAuthority('ADMIN');
  }

  getFormError(form: FormGroup, field: string): string | null {
    const control = form.get(field);
    if (control && control.touched && control.errors) {
      if (control.errors['required']) {
        return this.translationService.translate('validation.required');
      }
      if (control.errors['email']) {
        return this.translationService.translate('validation.email');
      }
      if (control.errors['minlength']) {
        const requiredLength = control.errors['minlength'].requiredLength;
        return this.translationService.translate('validation.minLength', [requiredLength]);
      }
    }
    return null;
  }

  getEventValue(event: Event): string {
    const target = event.target as HTMLInputElement | HTMLSelectElement;
    
    return target ? target.value : '';
  }

  formatDate(dateString: string): string {
    if (!dateString) return '';
    try {
      return new Date(dateString).toLocaleString();
    } catch (error) {
      return dateString;
    }
  }

  // Message display methods
  private showSuccessMessage(message: string): void {
    // Implement your success message display logic here
    console.log('SUCCESS:', message);
    // You might want to integrate with a toast service or notification system
  }

  private showErrorMessage(message: string): void {
    // Implement your error message display logic here
    console.error('ERROR:', message);
    // You might want to integrate with a toast service or notification system
  }

  // Track by functions
  trackByLogId(index: number, log: AuditLog): number {
    return log.id;
  }

  trackByPresetName(index: number, preset: ColorPreset): string {
    return preset.name;
  }

  trackByLanguageCode(index: number, lang: {code: string, name: string}): string {
    return lang.code;
  }

  trackByTimezoneValue(index: number, tz: TimezoneOption): string {
    return tz.value;
  }

  trackByDateFormat(index: number, format: DateFormatOption): string {
    return format.format;
  }
}