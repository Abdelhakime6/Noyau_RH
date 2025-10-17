import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface PayrollResponse {
  id: number;
  // Flattened employee fields (matching backend)
  employeeName: string;
  employeeMatricule: string;
  
  periodYear: number;
  periodMonth: number;
  periodDisplay: string;
  
  baseSalary: number;
  workedDays: number;
  absenceDays: number;
  unpaidLeaveDays: number;
  overtimeHours: number;
  
  transportAllowance: number;
  mealAllowance: number;
  overtimeAmount: number;
  bonus: number;
  grossSalary: number;
  
  socialSecurity: number;
  incomeTax: number;
  absenceDeduction: number;
  unpaidLeaveDeduction: number;
  advanceDeduction: number;
  otherDeductions: number;
  totalDeductions: number;
  netSalary: number;
  
  isGenerated: boolean;
  isApproved: boolean;
  approvedBy?: string;
  approvedAt?: string;
  generatedAt: string;
  paymentDate?: string;
  notes?: string;
}

export interface PayrollSummaryResponse {
  period: string;
  totalEmployees: number;
  generatedPayrolls: number;
  approvedPayrolls: number;
  totalPayrollAmount: number;
}

export interface GeneratePayrollRequest {
  year: number;
  month: number;
  employeeId?: number|null;
}

export interface ApprovePayrollRequest {
  approvedBy: string;
}

export interface UpdateDeductionsRequest {
  advanceDeduction: number;
  otherDeductions: number;
  notes?: string;
}

export interface BulkApproveRequest {
  payrollIds: number[];
  approvedBy: string;
}

export interface UpdateBonusRequest {
  bonus: number;
}

@Injectable({
  providedIn: 'root'
})
export class PayrollService {
  private apiUrl = 'http://localhost:8080/api/payroll';

  constructor(private http: HttpClient) {}

  // HR Endpoints
  generatePayroll(request: GeneratePayrollRequest): Observable<PayrollResponse[]> {
    return this.http.post<PayrollResponse[]>(`${this.apiUrl}/hr/generate`, request);
  }

  getAllPayrolls(): Observable<PayrollResponse[]> {
    return this.http.get<PayrollResponse[]>(`${this.apiUrl}/hr/all`);
  }

  getPayrollsByPeriod(year: number, month: number): Observable<PayrollResponse[]> {
    return this.http.get<PayrollResponse[]>(`${this.apiUrl}/hr/period/${year}/${month}`);
  }

  getPendingApprovals(): Observable<PayrollResponse[]> {
    return this.http.get<PayrollResponse[]>(`${this.apiUrl}/hr/pending`);
  }

  approvePayroll(payrollId: number, request: ApprovePayrollRequest): Observable<PayrollResponse> {
    return this.http.post<PayrollResponse>(`${this.apiUrl}/hr/${payrollId}/approve`, request);
  }

  updateDeductions(payrollId: number, request: UpdateDeductionsRequest): Observable<PayrollResponse> {
    return this.http.put<PayrollResponse>(`${this.apiUrl}/hr/${payrollId}/deductions`, request);
  }

  getPayrollSummary(year: number, month: number): Observable<PayrollSummaryResponse> {
    return this.http.get<PayrollSummaryResponse>(`${this.apiUrl}/hr/summary/${year}/${month}`);
  }

  getEmployeePayrolls(employeeId: number): Observable<PayrollResponse[]> {
    return this.http.get<PayrollResponse[]>(`${this.apiUrl}/hr/employee/${employeeId}`);
  }

  // NEW: Additional HR endpoints
  bulkApprove(request: BulkApproveRequest): Observable<PayrollResponse[]> {
    return this.http.post<PayrollResponse[]>(`${this.apiUrl}/hr/bulk-approve`, request);
  }

  deletePayroll(payrollId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/hr/${payrollId}`);
  }

  getPayrollStatistics(year: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/hr/statistics/${year}`);
  }

  getPayrollsByStatus(status: string): Observable<PayrollResponse[]> {
    return this.http.get<PayrollResponse[]>(`${this.apiUrl}/hr/status/${status}`);
  }

  updatePayrollBonus(payrollId: number, bonus: number): Observable<PayrollResponse> {
    const request: UpdateBonusRequest = { bonus };
    return this.http.put<PayrollResponse>(`${this.apiUrl}/hr/${payrollId}/bonus`, request);
  }

  // Employee Endpoints
  getMyPayrolls(): Observable<PayrollResponse[]> {
    return this.http.get<PayrollResponse[]>(`${this.apiUrl}/employee/my-payrolls`);
  }

  getMyPayrollDetails(payrollId: number): Observable<PayrollResponse> {
    return this.http.get<PayrollResponse>(`${this.apiUrl}/employee/payroll/${payrollId}`);
  }

  // Download Endpoints
  downloadPayslip(payrollId: number): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/download/${payrollId}`, {
      responseType: 'blob'
    });
  }

  getPayrollSettings(): Observable<any> {
  return this.http.get(`${this.apiUrl}/settings`);
}

updatePayrollSettings(settings: any): Observable<any> {
  return this.http.put(`${this.apiUrl}/settings`, settings);
}

  downloadLatestPayslip(): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/employee/download-latest`, {
      responseType: 'blob'
    });
  }

  // Utility methods
  getMonthName(month: number): string {
    const months = ['', 'Janvier', 'Février', 'Mars', 'Avril', 'Mai', 'Juin',
                   'Juillet', 'Août', 'Septembre', 'Octobre', 'Novembre', 'Décembre'];
    return months[month] || '';
  }

  downloadFile(blob: Blob, filename: string): void {
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = filename;
    link.click();
    window.URL.revokeObjectURL(url);
  }
}