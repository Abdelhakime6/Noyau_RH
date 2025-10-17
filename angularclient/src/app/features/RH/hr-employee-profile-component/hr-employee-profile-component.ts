import { Component, OnInit } from '@angular/core';
import { FormArray } from '@angular/forms';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { EmployeeProfileService, EmployeeProfile, EmployeeProfileDto, EmployeeStatus } from '../../../core/service/employee-profile-service';
import { DepartmentService, Department } from '../../../core/service/department-service';
import { PositionService, Position } from '../../../core/service/position-service';
import { TranslationService } from '../../../core/service/translation-service';
import { TranslatePipe } from '../../../core/pipes/translate.pipe';
import { NgIf } from '@angular/common';

@Component({
  selector: 'app-hr-employee-profile',
  imports: [CommonModule, FormsModule, ReactiveFormsModule, TranslatePipe],
  standalone: true,
  templateUrl: './hr-employee-profile-component.html',
  styleUrls: ['./hr-employee-profile-component.css']
})
export class HrEmployeeProfileComponent implements OnInit {
  profileForm: FormGroup;
  employees: EmployeeProfile[] = [];
  filteredEmployees: EmployeeProfile[] = [];
  departments: Department[] = [];
  positions: Position[] = [];
  availablePositions: Position[] = [];
  selectedEmployee: EmployeeProfile | null = null;
  isEditing = false;
  isLoading = false;
  errorMessage = '';
  successMessage = '';
  searchTerm = '';
  isManager = false;
  managers: EmployeeProfile[] = [];
  
  employeeStatuses = Object.values(EmployeeStatus);
  
  // Family situation options
  familySituations = ['Célibataire', 'Marié(e)', 'Divorcé(e)', 'Veuf(ve)', 'Pacsé(e)', 'Union libre'];

  constructor(
    private fb: FormBuilder,
    private employeeProfileService: EmployeeProfileService,
    private departmentService: DepartmentService,
    private positionService: PositionService,
    private translationService: TranslationService
  ) {
    this.profileForm = this.createForm();
  }

  ngOnInit(): void {
    this.loadEmployees();
    this.loadDepartments();
    this.loadPositions();
    this.loadManagers();
  }
translate(key: string, params?: any[]): string {
  return this.translationService.translate(key, params);
}
  private createForm(): FormGroup {
    return this.fb.group({
      // Basic personal info
      nom: ['', [Validators.required, Validators.minLength(2)]],
      prenom: ['', [Validators.required, Validators.minLength(2)]],
      email: ['', [Validators.required, Validators.email]],
      tel: ['', [Validators.pattern(/^[0-9+\-\s()]+$/)]],
      address: [''],
      birthDate: [''],
      nationalId: ['', [Validators.pattern(/^[A-Z0-9]+$/)]],
      emergencyContactPhone: ['', [Validators.pattern(/^[0-9+\-\s()]+$/)]],
      
      // Employment info
      dateRec: [''], // recruitment date
      dateEmbauche: [''], // hiring date
      matricule: [''],
      department: ['', Validators.required],
      position: ['', Validators.required],
      manager: [''],
      salaireBase: [0, [Validators.min(0)]],
      isManager: [false],
      status: [EmployeeStatus.ACTIF, Validators.required],
      
      // Social security and family info
      numeroSecuriteSociale: ['', [Validators.pattern(/^\d{13,15}$/)]],
      situationFamiliale: [''],
      nombrePersonnesCharge: [0, [Validators.min(0), Validators.max(20)]],
      
      // Skills
      competences: this.fb.array([])
    });
  }

  get competences(): FormArray {
    return this.profileForm.get('competences') as FormArray;
  }

  // Employee Search and Filter
  filterEmployees(): void {
    if (!this.searchTerm.trim()) {
      this.filteredEmployees = [...this.employees];
      return;
    }

    const term = this.searchTerm.toLowerCase();
    this.filteredEmployees = this.employees.filter(emp => 
      emp.nom?.toLowerCase().includes(term) ||
      emp.prenom?.toLowerCase().includes(term) ||
      emp.email?.toLowerCase().includes(term) ||
      emp.matricule?.toLowerCase().includes(term) ||
      emp.position?.toLowerCase().includes(term) ||
      emp.department?.toLowerCase().includes(term) ||
      emp.nationalId?.toLowerCase().includes(term)
    );
  }

  // Competence Management
  addCompetence(): void {
    this.competences.push(this.fb.control('', Validators.required));
  }

  removeCompetence(index: number): void {
    this.competences.removeAt(index);
  }

  // Data Loading
  loadEmployees(): void {
    this.isLoading = true;
    this.clearMessages();
    
    this.employeeProfileService.getAllProfiles().subscribe({
      next: (employees) => {
        this.employees = employees;
        this.filteredEmployees = [...employees];
        this.isLoading = false;
      },
      error: (error) => {
        this.errorMessage = 'Failed to load employees. Please try again.';
        this.isLoading = false;
        console.error('Error loading employees:', error);
      }
    });
  }

  loadManagers(): void {
  this.employeeProfileService.getAllManagers().subscribe({
    next: (managers) => {
      this.managers = managers;
    },
    error: (error) => {
      console.error('Error loading managers:', error);
    }
  });
}

  loadDepartments(): void {
    this.departmentService.getAllDepartments().subscribe({
      next: (departments) => {
        this.departments = departments;
      },
      error: (error) => {
        this.errorMessage = 'Failed to load departments.';
        console.error('Error loading departments:', error);
      }
    });
  }
trackByDepartmentName(index: number, dept: Department): string {
  return dept.nom;
}

trackByPositionTitle(index: number, position: Position): string {
  return position.titre;
}
  loadPositions(): void {
    this.positionService.getAllPositions().subscribe({
      next: (positions) => {
        this.positions = positions;
        this.updateAvailablePositions();
      },
      error: (error) => {
        this.errorMessage = 'Failed to load positions.';
        console.error('Error loading positions:', error);
      }
    });
  }

  onDepartmentChange(): void {
    this.updateAvailablePositions();
    this.profileForm.patchValue({ position: '' });
  }

  private updateAvailablePositions(): void {
    const selectedDepartmentName = this.profileForm.get('department')?.value;
    if (selectedDepartmentName) {
      this.availablePositions = this.positions.filter(pos => 
        pos.department?.nom === selectedDepartmentName
      );
    } else {
      this.availablePositions = [];
    }
  }

  // Employee Selection
  selectEmployee(employee: EmployeeProfile): void {
    this.selectedEmployee = employee;
    this.isEditing = true;
    this.populateForm(employee);
    this.clearMessages();
  }

  private populateForm(employee: EmployeeProfile): void {
    // Clear existing competences
    while (this.competences.length !== 0) {
      this.competences.removeAt(0);
    }

    // Add competences
    if (employee.competences && employee.competences.length > 0) {
      employee.competences.forEach(competence => {
        this.competences.push(this.fb.control(competence, Validators.required));
      });
    }

    this.profileForm.patchValue({
      // Basic personal info
      nom: employee.nom || '',
      prenom: employee.prenom || '',
      email: employee.email || '',
      tel: employee.tel || '',
      address: employee.address || '',
      birthDate: employee.birthDate ? employee.birthDate.split('T')[0] : '',
      nationalId: employee.nationalId || '',
      emergencyContactPhone: employee.emergencyContactPhone || '',
      
      // Employment info
      dateRec: employee.dateRec ? employee.dateRec.split('T')[0] : '',
      dateEmbauche: employee.dateEmbauche ? employee.dateEmbauche.split('T')[0] : '',
      matricule: employee.matricule || '',
      department: employee.department || '',
      position: employee.position || '',
      manager: employee.manager || '',
      isManager: employee.isManager || false,
      salaireBase: employee.salaireBase || 0,
      status: employee.status || EmployeeStatus.ACTIF,
      
      // Social security and family info
      numeroSecuriteSociale: employee.numeroSecuriteSociale || '',
      situationFamiliale: employee.situationFamiliale || '',
      nombrePersonnesCharge: employee.nombrePersonnesCharge || 0
    });

    // Update available positions after setting department
    this.updateAvailablePositions();
  }

  onSubmit(): void {
  if (this.profileForm.valid && this.selectedEmployee) {
    this.isLoading = true;
    this.clearMessages();

    const formValue = this.profileForm.value;
    const profileDto: EmployeeProfileDto = {
      // Basic personal info
      nom: formValue.nom,
      prenom: formValue.prenom,
      email: formValue.email,
      tel: formValue.tel,
      address: formValue.address,
      birthDate: formValue.birthDate ? formValue.birthDate + 'T00:00:00' : undefined,
      nationalId: formValue.nationalId,
      emergencyContactPhone: formValue.emergencyContactPhone,
      
      // Employment info
      dateRec: formValue.dateRec ? formValue.dateRec + 'T00:00:00' : undefined,
      dateEmbauche: formValue.dateEmbauche ? formValue.dateEmbauche + 'T00:00:00' : undefined,
      // matricule: formValue.matricule, // Remove this line - let backend auto-generate
      department: formValue.department,
      position: formValue.position,
      manager: formValue.manager,
      isManager: formValue.isManager,
      salaireBase: formValue.salaireBase,
      status: formValue.status,
      
      // Social security and family info
      numeroSecuriteSociale: formValue.numeroSecuriteSociale,
      situationFamiliale: formValue.situationFamiliale,
      nombrePersonnesCharge: formValue.nombrePersonnesCharge,
      
      // Skills
      competences: formValue.competences.filter((comp: string) => comp.trim() !== '')
    };

    this.employeeProfileService.updateProfileByHR(this.selectedEmployee.userId!, profileDto).subscribe({
      next: (updatedProfile) => {
        this.successMessage = 'Employee profile updated successfully!';
        this.isLoading = false;
        this.loadEmployees(); // This will refresh the list with the updated matricule
        this.selectedEmployee = updatedProfile;
        
        // Update the form with the new matricule from the server response
        this.profileForm.patchValue({
          matricule: updatedProfile.matricule
        });
        
        setTimeout(() => {
          this.successMessage = '';
        }, 3000);
      },
      error: (error) => {
        this.errorMessage = 'Failed to update employee profile. Please check your data and try again.';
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

      if (control instanceof FormGroup) {
        this.markFormGroupTouched(control);
      }
    });
  }

  resetForm(): void {
    this.profileForm.reset();
    this.selectedEmployee = null;
    this.isEditing = false;
    this.clearMessages();
    
    // Clear competences array
    while (this.competences.length !== 0) {
      this.competences.removeAt(0);
    }
    
    // Reset to default values
    this.profileForm.patchValue({
      salaireBase: 0,
      status: EmployeeStatus.ACTIF,
      nombrePersonnesCharge: 0
    });

    this.availablePositions = [];
  }

  isFieldInvalid(fieldName: string): boolean {
    const field = this.profileForm.get(fieldName);
    return !!(field && field.invalid && (field.dirty || field.touched));
  }
  toggleManagerStatus(): void {
  const currentValue = this.profileForm.get('isManager')?.value;
  this.profileForm.get('isManager')?.setValue(!currentValue);
  this.onManagerStatusChange();
}

  onManagerStatusChange(): void {
  if (this.profileForm.get('isManager')?.value) {
    this.profileForm.patchValue({ manager: null });
  }
}

  // Utility Methods
  private clearMessages(): void {
    this.errorMessage = '';
    this.successMessage = '';
  }

  // Keyboard Navigation Support
  onEmployeeKeyDown(event: KeyboardEvent, employee: EmployeeProfile): void {
    if (event.key === 'Enter' || event.key === ' ') {
      event.preventDefault();
      this.selectEmployee(employee);
    }
  }

  // Get employee status display
  getEmployeeStatusClass(status: string): string {
    switch(status) {
      case 'ACTIF': return 'status-active';
      case 'EN_CONGÉ': return 'status-leave';
      case 'SUSPENDU': return 'status-suspended';
      case 'RADIÉ': return 'status-terminated';
      case 'RETRAITÉ': return 'status-retired';
      case 'EN_ATTENTE': return 'status-pending';
      case 'APPROUVE': return 'status-approved';
      case 'REJETE': return 'status-rejected';
      default: return 'status-default';
    }
  }

  // Format date for display
  formatDate(dateString: string | undefined): string {
    if (!dateString) return 'Not specified';
    return new Date(dateString).toLocaleDateString();
  }

  // Get employee full name
  getEmployeeFullName(employee: EmployeeProfile): string {
    return `${employee.prenom || ''} ${employee.nom || ''}`.trim() || 'Unknown';
  }

  // Calculate years of service
  getYearsOfService(employee: EmployeeProfile): number {
    if (!employee.dateEmbauche && !employee.dateRec) return 0;
    const hireDate = new Date(employee.dateEmbauche || employee.dateRec!);
    const today = new Date();
    const diffTime = Math.abs(today.getTime() - hireDate.getTime());
    return Math.floor(diffTime / (1000 * 60 * 60 * 24 * 365));
  }

  // Track by function for performance
  trackByEmployeeId(index: number, employee: EmployeeProfile): any {
    return employee.id;
  }

  // Validation helpers
  isEmailUnique(email: string): boolean {
    if (!this.selectedEmployee) return true;
    return !this.employees.some(emp => 
      emp.email === email && emp.id !== this.selectedEmployee?.id
    );
  }

  isMatriculeUnique(matricule: string): boolean {
    if (!matricule || !this.selectedEmployee) return true;
    return !this.employees.some(emp => 
      emp.matricule === matricule && emp.id !== this.selectedEmployee?.id
    );
  }

  isNationalIdUnique(nationalId: string): boolean {
    if (!nationalId || !this.selectedEmployee) return true;
    return !this.employees.some(emp => 
      emp.nationalId === nationalId && emp.id !== this.selectedEmployee?.id
    );
  }
}