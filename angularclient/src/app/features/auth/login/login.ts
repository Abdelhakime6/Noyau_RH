import { Component, EventEmitter, Output } from '@angular/core';
import { AuthService } from '../../../core/service/auth-service';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { TranslatePipe } from '../../../core/pipes/translate.pipe';
import { TranslationService } from '../../../core/service/translation-service';
import { MatSpinner } from '@angular/material/progress-spinner';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule,FormsModule, MatButtonModule, MatFormFieldModule, MatInputModule,MatIcon, MatSpinner, TranslatePipe],
  templateUrl: './login.html',
  styleUrls: ['./login.css']
})
export class LoginComponent {
  email = '';
  password = '';
  errorMessage = '';
  isLoading = false;

  @Output() switchToRegister = new EventEmitter<void>();

  constructor(
    public authService: AuthService,
    private router: Router,
    private translationService: TranslationService
  ) {}

  onSubmit() {
  this.isLoading = true;
  this.errorMessage = '';

  this.authService.login(this.email, this.password).subscribe({
    next: () => {
      this.isLoading = false;
    },
    error: (err) => {
      this.errorMessage = err.error?.message || 'Login failed. Please check your credentials.';
      this.isLoading = false;
    }
  });
}

  onSwitchMode() {
  this.router.navigate(['/register']);
}
}