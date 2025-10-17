import { Component, OnInit } from '@angular/core';
import { AbsenceService, AbsenceRecord, AbsenceJustification } from '../../../core/service/absense-service';
import { EmployeeProfileService, EmployeeProfile } from '../../../core/service/employee-profile-service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../../core/service/auth-service';

@Component({
  selector: 'app-absence',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl:'absence.html',
  styleUrl:'absence.css'
})
export class AbsenceTestComponent implements OnInit {
  // Role detection
  isHR: boolean = false;
  isEmployee: boolean = false;

  // HR data
  employees: EmployeeProfile[] = [];
  selectedUserId: number | null = null;
  absenceDate: string = '';
  absencesByEmployee: AbsenceRecord[] = [];
  systemGeneratedAbsences: AbsenceRecord[] = [];
  pendingJustifications: AbsenceJustification[] = [];
  hrComments: { [key: number]: string } = {};
  absenceComments: string = '';

  // Employee data
  myAbsences: AbsenceRecord[] = [];
  myUnjustifiedAbsences: AbsenceRecord[] = [];
  myJustifications: AbsenceJustification[] = [];

  // Justification form 
  justificationReasons: { [date: string]: string } = {};
  justificationFiles: { [date: string]: File } = {};

  constructor(
    private absenceService: AbsenceService,
    private authService: AuthService,
    private employeeProfileService: EmployeeProfileService
  ) {}

  ngOnInit(): void {
    this.checkRole();

    if (this.isEmployee) {
      this.loadMyAbsences();
      this.loadMyUnjustifiedAbsences();
      this.loadMyJustifications();
    }

    if (this.isHR) {
      this.loadAllEmployees();
      this.loadSystemGeneratedAbsences();
      this.loadPendingJustifications();
    }
  }

  checkRole() {
    if (this.authService.hasAuthority('HR')) {
      this.isHR = true;
    } else if (this.authService.hasAuthority('EMPLOYEE')) {
      this.isEmployee = true;
    }
  }

  loadAllEmployees() {
    this.employeeProfileService.getAllProfiles()
      .subscribe(data => this.employees = data);
  }

  createAbsence() {
    if (!this.selectedUserId || !this.absenceDate) return;
    this.absenceService.createAbsenceRecord(this.selectedUserId, this.absenceDate, this.absenceComments || undefined)
      .subscribe(() => {
        this.getAbsencesByEmployee();
        this.absenceDate = ''; 
            this.absenceComments = '';
      });
  }

  deleteAbsence(id: number) {
    this.absenceService.deleteAbsenceRecord(id)
      .subscribe(() => this.getAbsencesByEmployee());
  }

  getAbsencesByEmployee() {
    if (!this.selectedUserId) return;
    this.absenceService.getAbsencesByEmployee(this.selectedUserId)
      .subscribe(data => this.absencesByEmployee = data);
  }

  loadSystemGeneratedAbsences() {
    this.absenceService.getSystemGeneratedAbsences()
      .subscribe(data => this.systemGeneratedAbsences = data);
  }

  loadPendingJustifications() {
    this.absenceService.getPendingJustifications()
      .subscribe(data => {
        this.pendingJustifications = data;
        data.forEach(j => {
          if (j.id) this.hrComments[j.id] = '';
        });
      });
  }

  approveJustification(id: number, comments: string) {
    this.absenceService.approveJustification(id, comments)
      .subscribe(() => {
        this.loadPendingJustifications();
        this.loadSystemGeneratedAbsences();
      });
  }

  rejectJustification(id: number, comments: string) {
    this.absenceService.rejectJustification(id, comments)
      .subscribe(() => {
        this.loadPendingJustifications();
        this.loadSystemGeneratedAbsences();
      });
  }

  loadMyAbsences() {
    this.absenceService.getMyAbsences()
      .subscribe(data => this.myAbsences = data);
  }

  loadMyUnjustifiedAbsences() {
    this.absenceService.getMyUnjustifiedAbsences()
      .subscribe(data => this.myUnjustifiedAbsences = data);
  }

  loadMyJustifications() {
    this.absenceService.getMyJustifications()
      .subscribe(data => this.myJustifications = data);
  }

  onFileSelected(event: any, absenceDate: string) {
    const file = event.target.files[0];
    if (file) {
      this.justificationFiles[absenceDate] = file;
    }
  }

  submitJustificationForAbsence(absenceDate: string) {
    const reason = this.justificationReasons[absenceDate];
    const file = this.justificationFiles[absenceDate];
    
    if (!reason) return;

    this.absenceService.submitJustification(absenceDate, reason, file)
      .subscribe(() => {
        this.loadMyJustifications();
        this.loadMyUnjustifiedAbsences();
        this.justificationReasons[absenceDate] = '';
        delete this.justificationFiles[absenceDate];
      });
  }

  getJustificationCardClass(status: string): string {
    switch (status.toLowerCase()) {
      case 'approved': return 'border-success';
      case 'rejected': return 'border-danger';
      case 'pending': return 'border-warning';
      default: return 'border-secondary';
    }
  }

  getStatusBadgeClass(status: string): string {
    switch (status.toLowerCase()) {
      case 'approved': return 'bg-success';
      case 'rejected': return 'bg-danger';
      case 'pending': return 'bg-warning text-dark';
      default: return 'bg-secondary';
    }
  }
}