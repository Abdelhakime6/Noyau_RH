import { Component } from '@angular/core';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { EmployeeProfileService, EmployeeProfile, EmployeeProfileDto } from '../../../core/service/employee-profile-service';
import { AuthService } from '../../../core/service/auth-service';

@Component({
  selector: 'app-emp-employee-profile',
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  standalone: true,
  templateUrl: './emp-employee-profile.html',
  styleUrl: './emp-employee-profile.css'
})
export class EmpEmployeeProfile {
  profileForm: FormGroup;
  currentEmployee: EmployeeProfile | null = null;
  isEditing = false;
  isLoading = false;
  errorMessage = '';
  successMessage = '';
  currentUserEmail: string = '';
  
  familySituations = ['Célibataire', 'Marié(e)', 'Divorcé(e)', 'Veuf(ve)', 'Pacsé(e)', 'Union libre'];

  constructor(
    private fb: FormBuilder,
    private employeeProfileService: EmployeeProfileService,
    private authService: AuthService
  ) {
    this.profileForm = this.createForm();
  }

  ngOnInit(): void {
    const currentUser = this.authService.getCurrentUser();
    if (currentUser && currentUser.email) {
      this.currentUserEmail = currentUser.email;
      this.loadCurrentEmployeeProfile();
    } else {
      this.errorMessage = 'Unable to identify current user';
    }
  }

  private createForm(): FormGroup {
    return this.fb.group({
      tel: ['', [Validators.pattern(/^[0-9+\-\s()]+$/)]],
      address: [''],
      emergencyContactPhone: ['', [Validators.pattern(/^[0-9+\-\s()]+$/)]],
      
      numeroSecuriteSociale: ['', [Validators.pattern(/^\d{13,15}$/)]],
      situationFamiliale: [''],
      nombrePersonnesCharge: [0, [Validators.min(0), Validators.max(20)]]
    });
  }

  loadCurrentEmployeeProfile(): void {
    this.isLoading = true;
    this.employeeProfileService.getProfile(this.currentUserEmail).subscribe({
      next: (employee) => {
        this.currentEmployee = employee;
        this.populateForm(employee);
        this.isLoading = false;
      },
      error: (error) => {
        this.errorMessage = 'Failed to load your profile';
        this.isLoading = false;
        console.error('Error loading profile:', error);
      }
    });
  }

  private populateForm(employee: EmployeeProfile): void {
    this.profileForm.patchValue({
      tel: employee.tel || '',
      address: employee.address || '',
      emergencyContactPhone: employee.emergencyContactPhone || '',
      numeroSecuriteSociale: employee.numeroSecuriteSociale || '',
      situationFamiliale: employee.situationFamiliale || '',
      nombrePersonnesCharge: employee.nombrePersonnesCharge || 0
    });
  }

  startEditing(): void {
    this.isEditing = true;
    this.errorMessage = '';
    this.successMessage = '';
  }

  onSubmit(): void {
    if (this.profileForm.valid && this.currentEmployee) {
      this.isLoading = true;
      this.errorMessage = '';
      this.successMessage = '';

      const formValue = this.profileForm.value;
      const profileDto: EmployeeProfileDto = {
        tel: formValue.tel,
        address: formValue.address,
        emergencyContactPhone: formValue.emergencyContactPhone,
        numeroSecuriteSociale: formValue.numeroSecuriteSociale,
        situationFamiliale: formValue.situationFamiliale,
        nombrePersonnesCharge: formValue.nombrePersonnesCharge
      };

      this.employeeProfileService.updateProfileByEmployee(this.currentUserEmail, profileDto).subscribe({
        next: (updatedProfile) => {
          this.successMessage = 'Your profile has been updated successfully!';
          this.isLoading = false;
          this.currentEmployee = updatedProfile;
          this.isEditing = false;
          
          // Auto-hide success message after 5 seconds
          setTimeout(() => {
            this.successMessage = '';
          }, 5000);
        },
        error: (error) => {
          this.errorMessage = 'Failed to update your profile. Please check your information and try again.';
          this.isLoading = false;
          console.error('Error updating profile:', error);
        }
      });
    } else {
      this.markFormGroupTouched(this.profileForm);
      this.errorMessage = 'Please fill in all required fields correctly.';
    }
  }

  private markFormGroupTouched(formGroup: FormGroup): void {
    Object.keys(formGroup.controls).forEach(key => {
      const control = formGroup.get(key);
      control?.markAsTouched();
    });
  }

  cancelEditing(): void {
    this.isEditing = false;
    this.errorMessage = '';
    this.successMessage = '';
   
    // Reset form to original values
    if (this.currentEmployee) {
      this.populateForm(this.currentEmployee);
    }
  }

  isFieldInvalid(fieldName: string): boolean {
    const field = this.profileForm.get(fieldName);
    return !!(field && field.invalid && (field.dirty || field.touched));
  }

  // Utility methods
  formatDate(dateString: string | undefined): string {
    if (!dateString) return 'Not specified';
    return new Date(dateString).toLocaleDateString();
  }

  getEmployeeFullName(): string {
    if (!this.currentEmployee) return 'Unknown';
    return `${this.currentEmployee.prenom || ''} ${this.currentEmployee.nom || ''}`.trim() || 'Unknown';
  }

  calculateYearsOfService(): number {
    if (!this.currentEmployee || (!this.currentEmployee.dateEmbauche && !this.currentEmployee.dateRec)) return 0;
    const hireDate = new Date(this.currentEmployee.dateEmbauche || this.currentEmployee.dateRec!);
    const today = new Date();
    const diffTime = Math.abs(today.getTime() - hireDate.getTime());
    return Math.floor(diffTime / (1000 * 60 * 60 * 24 * 365));
  }

  getStatusDisplayClass(): string {
    if (!this.currentEmployee?.status) return 'status-default';
    switch(this.currentEmployee.status) {
      case 'ACTIF': return 'status-active';
      case 'EN_CONGÉ': return 'status-leave';
      case 'SUSPENDU': return 'status-suspended';
      default: return 'status-default';
    }
  }
}