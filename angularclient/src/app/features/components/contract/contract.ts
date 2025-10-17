import { Component, OnInit, OnChanges, Input } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ContractService, ContractRequest, Contract } from '../../../core/service/contract-service';
import { EmployeeProfileService, EmployeeProfile } from '../../../core/service/employee-profile-service';
import { CommonModule, NgIf  } from '@angular/common';
import { ReactiveFormsModule, FormsModule } from '@angular/forms';
import { AuthService } from '../../../core/service/auth-service';

@Component({
  selector: 'app-contract-management',
  standalone:true,
  imports:[CommonModule, ReactiveFormsModule, FormsModule ],
  templateUrl: './contract.html',
  styleUrls: ['./contract.css']
})
export class ContractManagementComponent implements OnInit, OnChanges {
  @Input() employeeId: number | null = null;
  @Input() currentEmployee: EmployeeProfile | null = null;
  @Input() isHRView: boolean = false;
  @Input() selectedEmployeeId: number | null = null;

  contractForm!: FormGroup;
  contract: Contract | null = null;
  isLoading = false;
  successMessage = '';
  errorMessage = '';
  showCreateForm = false;
  isEditing = false;
  
  employees: EmployeeProfile[] = [];
  filteredEmployees: EmployeeProfile[] = [];
  searchTerm = '';

  contractTypes = [
    { value: 'CDI', label: 'Permanent Contract' },
    { value: 'CDD', label: 'Temporary Contract' },
    { value: 'STAGE', label: 'stage' },
  ];

  constructor(
    private fb: FormBuilder,
    private contractService: ContractService,
    private employeeProfileService: EmployeeProfileService,
    private authService: AuthService 
  ) {
    this.initializeForm();
  }

  ngOnInit(): void {
    this.determineUserContext();
    if (this.isHRView) {
      this.loadAllEmployees();
    }
    this.determineEmployeeIdAndLoad();
  }

  ngOnChanges(): void {
    if (this.isHRView && this.selectedEmployeeId) {
      this.loadEmployeeAndContract(this.selectedEmployeeId);
    }
  }

  private loadAllEmployees(): void {
    this.employeeProfileService.getAllProfiles().subscribe({
      next: (employees: EmployeeProfile[]) => {
        this.employees = employees;
        this.filteredEmployees = [...employees];
      },
      error: (error: any) => {
        console.error('Error loading employees:', error);
        this.errorMessage = 'Failed to load employees.';
      }
    });
  }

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
      emp.department?.toLowerCase().includes(term)
    );
  }

  selectEmployee(employee: EmployeeProfile): void {
    this.currentEmployee = employee;
    this.employeeId = employee.id!;
    this.clearMessages();
    this.showCreateForm = false;
    this.isEditing = false;
    this.loadExistingContract(employee.id!);
  }

  clearEmployeeSelection(): void {
    this.currentEmployee = null;
    this.employeeId = null;
    this.contract = null;
    this.showCreateForm = false;
    this.isEditing = false;
    this.clearMessages();
  }

  getEmployeeFullName(employee: EmployeeProfile): string {
    return `${employee.prenom || ''} ${employee.nom || ''}`.trim() || 'Unknown';
  }

  private determineUserContext(): void {
    // Automatically determine if this is HR view based on user authorities
    // This works whether component is used as route or with inputs
    if (!this.isHRView) { // Only auto-detect if not explicitly set via input
      this.isHRView = this.authService.hasAuthority('HR');
    }
    
    console.log('User context determined - isHRView:', this.isHRView);
    console.log('User authorities:', this.authService.getCurrentUser()?.authorities);
  }

  private determineEmployeeIdAndLoad(): void {
    if (this.isHRView) {
      // HR View: Only load if a specific employee is selected
      if (this.selectedEmployeeId) {
        this.loadEmployeeAndContract(this.selectedEmployeeId);
      } else if (this.employeeId) {
        this.loadEmployeeAndContract(this.employeeId);
      }
      // For HR without selectedEmployeeId, don't load anything - they should select an employee first
      // IMPORTANT: Don't call loadCurrentUserProfile for HR users
    } else {
      // Employee View: Load their own profile and contract
      if (this.employeeId) {
        this.loadEmployeeAndContract(this.employeeId);
      } else {
        // Only load current user profile if it's NOT an HR view
        this.loadCurrentUserProfile();
      }
    }
  }

  private loadCurrentUserProfile(): void {
    // This should only be called for employee users, not HR
    if (this.isHRView) {
      console.warn('loadCurrentUserProfile called for HR user - this should not happen');
      return;
    }

    this.isLoading = true;
    
    const currentUser = this.authService.getCurrentUser();
    if (currentUser && currentUser.email) {
      this.employeeProfileService.getProfile(currentUser.email).subscribe({
        next: (profile: EmployeeProfile) => {
          this.currentEmployee = profile;
          this.employeeId = profile.id!;
          this.loadExistingContract(profile.id!);
        },
        error: (error: any) => {
          this.errorMessage = 'Failed to load your profile.';
          this.isLoading = false;
          console.error('Error loading current profile:', error);
        }
      });
    } else {
      this.errorMessage = 'Unable to identify current user email.';
      this.isLoading = false;
    }
  }

  private loadEmployeeAndContract(employeeId: number): void {
    this.isLoading = true;
    
    if (!this.currentEmployee || this.currentEmployee.id !== employeeId) {
      // Get employee by ID using getAllProfiles and filtering
      this.employeeProfileService.getAllProfiles().subscribe({
        next: (profiles: EmployeeProfile[]) => {
          const employee = profiles.find(p => p.id === employeeId);
          if (employee) {
            this.currentEmployee = employee;
            this.employeeId = employeeId;
            this.loadExistingContract(employeeId);
          } else {
            this.errorMessage = 'Employee not found.';
            this.isLoading = false;
          }
        },
        error: (error: any) => {
          this.errorMessage = 'Failed to load employee details.';
          this.isLoading = false;
          console.error('Error loading employees:', error);
        }
      });
    } else {
      this.employeeId = employeeId;
      this.loadExistingContract(employeeId);
    }
  }

  private loadExistingContract(employeeId: number): void {
    this.contractService.getContractByEmployeeId(employeeId).subscribe({
      next: (contract: Contract) => {
        this.contract = contract;
        this.isLoading = false;
      },
      error: (error: any) => {
        // Contract not found is normal for new employees
        if (error.status === 404) {
          this.contract = null;
        } else {
          this.errorMessage = 'Failed to load contract information.';
          console.error('Error loading contract:', error);
        }
        this.isLoading = false;
      }
    });
  }

  private initializeForm(): void {
    this.contractForm = this.fb.group({
      contractType: ['PERMANENT', Validators.required],
       NomEntreprise: ['', Validators.required],
    AddresseEntreprise: ['', Validators.required],
      dateDebut: ['', Validators.required],
      dateFin: [''],
      salaire: ['', [Validators.required, Validators.min(0)]],
      periodeEssaiMois: [3, [Validators.required, Validators.min(0), Validators.max(12)]],
      congeAnnuel: [22, [Validators.required, Validators.min(0), Validators.max(50)]],
      location: ['', Validators.required],
      clausesSpeciales: ['']
    });

    this.contractForm.get('contractType')?.valueChanges.subscribe(type => {
      const dateFin = this.contractForm.get('dateFin');
      if (type === 'CDD' || type === 'STAGE') {
        dateFin?.setValidators([Validators.required]);
      } else {
        dateFin?.clearValidators();
      }
      dateFin?.updateValueAndValidity();
    });
  }

  createContract(): void {
    if (this.contractForm.invalid) {
      this.markFormGroupTouched();
      return;
    }

    if (!this.employeeId) {
      this.errorMessage = 'Employee information is missing.';
      return;
    }

    this.isLoading = true;
    this.clearMessages();

    const contractRequest: ContractRequest = {
      employeeId: this.employeeId,
      ...this.contractForm.value
    };

    this.contractService.createContract(contractRequest).subscribe({
      next: (response: Contract) => {
        this.contract = response;
        this.successMessage = 'Contract created successfully!';
        this.showCreateForm = false;
        this.isEditing = false;
        this.isLoading = false;
      },
      error: (error: any) => {
        this.errorMessage = 'Failed to create contract. Please try again.';
        console.error('Contract creation error:', error);
        this.isLoading = false;
      }
    });
  }

  updateContract(): void {
    if (this.contractForm.invalid || !this.contract) {
      this.markFormGroupTouched();
      return;
    }

    this.isLoading = true;
    this.clearMessages();

    const contractRequest: ContractRequest = {
      employeeId: this.employeeId!,
      ...this.contractForm.value
    };

    this.contractService.updateContract(this.contract.id, contractRequest).subscribe({
      next: (response: Contract) => {
        this.contract = response;
        this.successMessage = 'Contract updated successfully!';
        this.isEditing = false;
        this.isLoading = false;
      },
      error: (error: any) => {
        this.errorMessage = 'Failed to update contract. Please try again.';
        console.error('Contract update error:', error);
        this.isLoading = false;
      }
    });
  }

  startEditing(): void {
    if (!this.contract) return;
    
    this.isEditing = true;
    this.showCreateForm = false;
    this.clearMessages();
    
    this.contractForm.patchValue({
      contractType: this.contract.contractType,
      NomEntreprise: this.contract.NomEntreprise,
  AddresseEntreprise: this.contract.AddresseEntreprise,
      dateDebut: this.contract.dateDebut,
      dateFin: this.contract.dateFin || '',
      salaire: this.contract.salaire,
      periodeEssaiMois: this.contract.periodeEssaiMois,
      congeAnnuel: this.contract.conge_annuel,
      location: this.contract.location,
      clausesSpeciales: this.contract.clauses_speciales || ''
    });
  }

  cancelEditing(): void {
    this.isEditing = false;
    this.showCreateForm = false;
    this.contractForm.reset();
    this.initializeForm();
    this.clearMessages();
  }

  deleteContract(): void {
    if (!this.contract || !this.isHRView) return;
    
    if (!confirm('Are you sure you want to delete this contract? This action cannot be undone.')) {
      return;
    }

    this.isLoading = true;
    this.clearMessages();

    this.contractService.deleteContract(this.contract.id).subscribe({
      next: () => {
        this.contract = null;
        this.successMessage = 'Contract deleted successfully!';
        this.isLoading = false;
      },
      error: (error: any) => {
        this.errorMessage = 'Failed to delete contract. Please try again.';
        console.error('Contract deletion error:', error);
        this.isLoading = false;
      }
    });
  }

  onSubmit(): void {
    if (this.isEditing && this.contract) {
      this.updateContract();
    } else {
      this.createContract();
    }
  }

  downloadContract(): void {
    if (!this.contract?.id) return;

    this.isLoading = true;
    this.clearMessages();

    this.contractService.downloadContractPdf(this.contract.id).subscribe({
      next: (response: any) => {
        this.downloadFile(response);
        this.successMessage = 'Contract downloaded successfully!';
        this.isLoading = false;
      },
      error: (error: any) => {
        this.errorMessage = 'Failed to download contract. Please try again.';
        console.error('Contract download error:', error);
        this.isLoading = false;
      }
    });
  }

  viewContract(): void {
    if (!this.contract?.id) return;

    this.isLoading = true;
    this.clearMessages();

    this.contractService.viewContractPdf(this.contract.id).subscribe({
      next: (blob: Blob) => {
        this.openPdfInNewTab(blob);
        this.isLoading = false;
      },
      error: (error: any) => {
        this.errorMessage = 'Failed to view contract. Please try again.';
        console.error('Contract view error:', error);
        this.isLoading = false;
      }
    });
  }

  private downloadFile(response: any): void {
    const blob = response.body;
    const filename = this.getFilenameFromResponse(response) || `contract_${this.employeeId}.pdf`;

    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = filename;
    link.click();
    window.URL.revokeObjectURL(url);
  }

  private openPdfInNewTab(blob: Blob): void {
    const url = window.URL.createObjectURL(blob);
    window.open(url, '_blank');
    window.URL.revokeObjectURL(url);
  }

  private getFilenameFromResponse(response: any): string {
    const contentDisposition = response.headers.get('content-disposition');
    if (contentDisposition) {
      const filenameMatch = contentDisposition.match(/filename="(.+)"/);
      if (filenameMatch) {
        return filenameMatch[1];
      }
    }
    return '';
  }

  private markFormGroupTouched(): void {
    Object.keys(this.contractForm.controls).forEach(key => {
      const control = this.contractForm.get(key);
      control?.markAsTouched();
    });
  }

  private clearMessages(): void {
    this.successMessage = '';
    this.errorMessage = '';
  }

  isFieldInvalid(fieldName: string): boolean {
    const field = this.contractForm.get(fieldName);
    return !!(field && field.invalid && field.touched);
  }

  toggleCreateForm(): void {
    if (this.isEditing) {
      this.cancelEditing();
    }
    this.showCreateForm = !this.showCreateForm;
    this.clearMessages();
  }

  cancelCreate(): void {
    this.showCreateForm = false;
    this.contractForm.reset();
    this.initializeForm();
    this.clearMessages();
  }

  canModifyContract(): boolean {
    return this.isHRView;
  }

  canViewContract(): boolean {
    return true;
  }

  getEmployeeDisplayName(): string {
    if (!this.currentEmployee) return 'Unknown Employee';
    return `${this.currentEmployee.prenom || ''} ${this.currentEmployee.nom || ''}`.trim() || 'Unknown Employee';
  }

  formatCurrency(amount: number): string {
    return new Intl.NumberFormat('fr-MA', {
      style: 'currency',
      currency: 'MAD'
    }).format(amount);
  }

  formatDate(dateString: string): string {
    if (!dateString) return 'Not specified';
    return new Date(dateString).toLocaleDateString('fr-FR');
  }

  getContractStatus(): string {
    if (!this.contract) return '';
    
    const now = new Date();
    const startDate = new Date(this.contract.dateDebut);
    const endDate = this.contract.dateFin ? new Date(this.contract.dateFin) : null;
    
    if (now < startDate) return 'PENDING';
    if (endDate && now > endDate) return 'EXPIRED';
    return 'ACTIVE';
  }

  getContractStatusClass(): string {
    const status = this.getContractStatus();
    switch(status) {
      case 'ACTIVE': return 'status-active';
      case 'PENDING': return 'status-pending';
      case 'EXPIRED': return 'status-expired';
      default: return 'status-default';
    }
  }

  trackByEmployeeId(index: number, employee: EmployeeProfile): any {
    return employee.id;
  }

  onEmployeeKeyDown(event: KeyboardEvent, employee: EmployeeProfile): void {
    if (event.key === 'Enter' || event.key === ' ') {
      event.preventDefault();
      this.selectEmployee(employee);
    }
  }
}