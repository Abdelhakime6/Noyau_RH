

import { Component, OnInit } from '@angular/core';
import { PayrollService, PayrollResponse, PayrollSummaryResponse, GeneratePayrollRequest, UpdateDeductionsRequest } from '../../../core/service/payroll-service';
import { AuthService } from '../../../core/service/auth-service';
import { EmployeeProfileService, EmployeeProfile } from '../../../core/service/employee-profile-service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PayslipEditorComponent } from '../payroll-editor/payroll-editor';

@Component({
  selector: 'app-payroll',
  standalone: true,
  imports: [CommonModule, FormsModule, PayslipEditorComponent],
  templateUrl: './payroll.html',
  styleUrls: ['./payroll.css']
})
export class PayrollComponent implements OnInit {
  
  // User context
  isHR: boolean = false;
  isEmployee: boolean = false;
  currentUser: any;

  // Data
  payrolls: PayrollResponse[] = [];
  employees: EmployeeProfile[] = [];
  payrollSummary: PayrollSummaryResponse | null = null;
  
  // UI State
  loading: boolean = false;
  activeTab: string = 'list';
  
  // Filters and form data
  selectedYear: number = new Date().getFullYear();
  selectedMonth: number = new Date().getMonth() + 1;
  
  // Generate payroll form
  generateForm = {
    year: new Date().getFullYear(),
    month: new Date().getMonth() + 1,
    employeeId: null as number | null
  };

  // Edit deductions modal
  editDeductionsModal = {
    show: false,
    payrollId: null as number | null,
    form: {
      advanceDeduction: 0,
      otherDeductions: 0,
      notes: ''
    }
  };

  // Payslip Editor
  payslipEditor = {
    show: false,
    selectedPayroll: null as PayrollResponse | null
  };

  // Months for dropdown
  months = [
    {value: 1, label: 'Janvier'}, {value: 2, label: 'Février'}, {value: 3, label: 'Mars'},
    {value: 4, label: 'Avril'}, {value: 5, label: 'Mai'}, {value: 6, label: 'Juin'},
    {value: 7, label: 'Juillet'}, {value: 8, label: 'Août'}, {value: 9, label: 'Septembre'},
    {value: 10, label: 'Octobre'}, {value: 11, label: 'Novembre'}, {value: 12, label: 'Décembre'}
  ];

  // Years for dropdown
  years: number[] = [];

  payrollSettings: any = {};
  settingsLoading: boolean = false;

  constructor(
    public payrollService: PayrollService,
    private authService: AuthService,
    private employeeService: EmployeeProfileService
  ) {
    // Generate years array
    const currentYear = new Date().getFullYear();
    for (let i = currentYear - 2; i <= currentYear + 1; i++) {
      this.years.push(i);
    }
  }

  ngOnInit(): void {
    this.checkUserRole();
    this.loadInitialData();
  }

  private checkUserRole(): void {
    this.currentUser = this.authService.getCurrentUser();
    this.isHR = this.authService.hasAuthority('HR') || this.authService.hasAuthority('ADMIN');
    this.isEmployee = this.authService.hasAuthority('EMPLOYEE');
  }

  private loadInitialData(): void {
    if (this.isHR) {
      this.loadEmployees();
      this.loadPayrollSummary();
      this.loadPayrolls();
      this.activeTab = 'summary';
    } else if (this.isEmployee) {
      this.loadMyPayrolls();
      this.activeTab = 'my-payrolls';
    }
  }

  // Data loading methods
  loadPayrolls(): void {
    this.loading = true;
    const loadMethod = this.activeTab === 'pending' ? 
      this.payrollService.getPendingApprovals() :
      this.payrollService.getPayrollsByPeriod(this.selectedYear, this.selectedMonth);
    
    loadMethod.subscribe({
      next: (data) => {
        this.payrolls = data;
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading payrolls:', error);
        this.loading = false;
      }
    });
  }

  loadMyPayrolls(): void {
    this.loading = true;
    this.payrollService.getMyPayrolls().subscribe({
      next: (data) => {
        this.payrolls = data;
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading my payrolls:', error);
        this.loading = false;
      }
    });
  }

  loadPayrollSummary(): void {
    this.payrollService.getPayrollSummary(this.selectedYear, this.selectedMonth).subscribe({
      next: (data) => {
        this.payrollSummary = data;
      },
      error: (error) => {
        console.error('Error loading summary:', error);
      }
    });
  }

  loadEmployees(): void {
    this.employeeService.getAllProfiles().subscribe({
      next: (data) => {
        this.employees = data.filter(emp => emp.status === 'ACTIF');
      },
      error: (error) => {
        console.error('Error loading employees:', error);
      }
    });
  }

  // Actions
  generatePayroll(): void {
    if (!this.generateForm.year || !this.generateForm.month) {
      alert('Veuillez sélectionner une année et un mois');
      return;
    }

    this.loading = true;
    const request: GeneratePayrollRequest = {
      year: this.generateForm.year,
      month: this.generateForm.month,
      employeeId: this.generateForm.employeeId
    };

    this.payrollService.generatePayroll(request).subscribe({
      next: (data) => {
        alert(`Fiche de paie générée avec succès pour ${data.length} employé(s)`);
        this.loadPayrolls();
        this.loadPayrollSummary();
        this.loading = false;
      },
      error: (error) => {
        alert('Erreur lors de la génération: ' + (error.error?.message || error.message));
        this.loading = false;
      }
    });
  }

  loadPayrollSettings(): void {
  this.payrollService.getPayrollSettings().subscribe({
    next: (data) => {
      this.payrollSettings = data;
    },
    error: (error) => {
      console.error('Error loading settings:', error);
    }
  });
}

savePayrollSettings(): void {
  this.settingsLoading = true;
  this.payrollService.updatePayrollSettings(this.payrollSettings).subscribe({
    next: () => {
      alert('Paramètres sauvegardés avec succès');
      this.settingsLoading = false;
    },
    error: (error) => {
      alert('Erreur lors de la sauvegarde: ' + (error.error?.message || error.message));
      this.settingsLoading = false;
    }
  });
}


  approvePayroll(payrollId: number): void {
    const approvedBy = `${this.currentUser.prenom} ${this.currentUser.nom}`;
    
    this.payrollService.approvePayroll(payrollId, { approvedBy: approvedBy }).subscribe({
      next: () => {
        alert('Fiche de paie approuvée avec succès');
        this.loadPayrolls();
        this.loadPayrollSummary();
      },
      error: (error) => {
        alert('Erreur lors de l\'approbation: ' + (error.error?.message || error.message));
      }
    });
  }

  deletePayroll(payrollId: number):void{
    const deletedBy = `${this.currentUser.prenom} ${this.currentUser.nom}`;
    
    this.payrollService.deletePayroll(payrollId).subscribe({
      next: () => {
        alert('Fiche de paie supprimé avec succès');
        this.loadPayrolls();
        this.loadPayrollSummary();
      },
      error: (error) => {
        alert('Erreur lors de suppression: ' + (error.error?.message || error.message));
      }
    });

  }

  openEditDeductions(payroll: PayrollResponse): void {
    this.editDeductionsModal = {
      show: true,
      payrollId: payroll.id,
      form: {
        advanceDeduction: payroll.advanceDeduction || 0,
        otherDeductions: payroll.otherDeductions || 0,
        notes: payroll.notes || ''
      }
    };
  }

  saveDeductions(): void {
    if (!this.editDeductionsModal.payrollId) return;

    const request: UpdateDeductionsRequest = {
      advanceDeduction: this.editDeductionsModal.form.advanceDeduction,
      otherDeductions: this.editDeductionsModal.form.otherDeductions,
      notes: this.editDeductionsModal.form.notes
    };

    this.payrollService.updateDeductions(this.editDeductionsModal.payrollId, request).subscribe({
      next: () => {
        alert('Déductions mises à jour avec succès');
        this.closeEditDeductions();
        this.loadPayrolls();
      },
      error: (error) => {
        alert('Erreur lors de la mise à jour: ' + (error.error?.message || error.message));
      }
    });
  }

  closeEditDeductions(): void {
    this.editDeductionsModal = {
      show: false,
      payrollId: null,
      form: { advanceDeduction: 0, otherDeductions: 0, notes: '' }
    };
  }

  // New method for opening payslip editor
  openPayslipEditor(payroll: PayrollResponse): void {
    this.payslipEditor.selectedPayroll = payroll;
    this.payslipEditor.show = true;
  }

  closePayslipEditor(): void {
    this.payslipEditor.show = false;
    this.payslipEditor.selectedPayroll = null;
  }

  // Legacy download method (kept for backward compatibility)
  downloadPayslip(payrollId: number, employeeMatricule: string, year: number, month: number): void {
    const payroll = this.payrolls.find(p => p.id === payrollId);
    if (payroll) {
      this.openPayslipEditor(payroll);
    } else {
      alert('Fiche de paie introuvable');
    }
  }

  // Quick download without editor (for users who don't want to customize)
  quickDownloadPayslip(payroll: PayrollResponse): void {
    this.openPayslipEditor(payroll);
  }

  // UI methods
  setActiveTab(tab: string): void {
    this.activeTab = tab;
    
    if (tab === 'pending') {
      this.loadPayrolls();
    } else if (tab === 'list') {
      this.loadPayrolls();
    } else if (tab === 'summary') {
      this.loadPayrollSummary();
    }
    else if (tab === 'settings') {
    this.loadPayrollSettings();
  }}

  onPeriodChange(): void {
    this.loadPayrolls();
    if (this.isHR) {
      this.loadPayrollSummary();
    }
  }

  formatCurrency(amount: number): string {
    return new Intl.NumberFormat('fr-MA', {
      style: 'currency',
      currency: 'MAD'
    }).format(amount);
  }

  getStatusClass(payroll: PayrollResponse): string {
    if (payroll.isApproved) return 'badge bg-success';
    if (payroll.isGenerated) return 'badge bg-warning';
    return 'badge bg-secondary';
  }

  getStatusText(payroll: PayrollResponse): string {
    if (payroll.isApproved) return 'Approuvée';
    if (payroll.isGenerated) return 'En attente';
    return 'Brouillon';
  }
}