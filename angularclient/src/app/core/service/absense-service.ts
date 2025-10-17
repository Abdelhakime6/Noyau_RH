import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface AbsenceRecord {
  id?: number;
  employee?: any;
  absenceDate: string;
  absenceType: string;
  createdBySystem?: boolean;
  isPaid?: boolean;
  comments?: string;
}

export interface AbsenceJustification {
  id?: number;
  employee?: any;
  dateAbsence: string;
  reason: string;
  status: string;
  documentPath?: string;
  submittedAt?: string;
  processedAt?: string;
  processedBy?: string;
  hrComments?: string;
}

@Injectable({
  providedIn: 'root'
})
export class AbsenceService {
  private apiUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  // ================= HR ENDPOINTS =================
  
createAbsenceRecord(employeeId: number, date: string, comments?: string): Observable<AbsenceRecord> {
  let params = new HttpParams()
    .set('employeeId', employeeId.toString())
    .set('date', date)
    .set('systemGenerated', 'false');
  
  if (comments && comments.trim()) {
    params = params.set('comments', comments.trim());
  }
  
  return this.http.post<AbsenceRecord>(`${this.apiUrl}/absences/hr/create`, null, { params });
}

  deleteAbsenceRecord(recordId: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/absences/hr/${recordId}`);
  }

  getAbsencesByEmployee(employeeId: number): Observable<AbsenceRecord[]> {
    return this.http.get<AbsenceRecord[]>(`${this.apiUrl}/absences/hr/employee/${employeeId}`);
  }

  getSystemGeneratedAbsences(): Observable<AbsenceRecord[]> {
    return this.http.get<AbsenceRecord[]>(`${this.apiUrl}/absences/hr/system-generated`);
  }

  processAbsencesForDate(date: string): Observable<any> {
    const params = new HttpParams().set('date', date);
    return this.http.post(`${this.apiUrl}/absences/hr/process-date`, null, { params });
  }

  countUnjustifiedAbsences(employeeId: number, month: number, year: number): Observable<any> {
    const params = new HttpParams()
      .set('month', month.toString())
      .set('year', year.toString());
    
    return this.http.get(`${this.apiUrl}/absences/hr/employee/${employeeId}/count`, { params });
  }

  // Justification management for HR
  getPendingJustifications(): Observable<AbsenceJustification[]> {
    return this.http.get<AbsenceJustification[]>(`${this.apiUrl}/absence-justifications/hr/pending`);
  }

  getJustificationsByEmployee(employeeId: number): Observable<AbsenceJustification[]> {
    return this.http.get<AbsenceJustification[]>(`${this.apiUrl}/absence-justifications/hr/employee/${employeeId}`);
  }

  approveJustification(justificationId: number, hrComments: string): Observable<AbsenceJustification> {
    const params = new HttpParams().set('hrComments', hrComments);
    return this.http.put<AbsenceJustification>(`${this.apiUrl}/absence-justifications/hr/${justificationId}/approve`, null, { params });
  }

  rejectJustification(justificationId: number, hrComments: string): Observable<AbsenceJustification> {
    const params = new HttpParams().set('hrComments', hrComments);
    return this.http.put<AbsenceJustification>(`${this.apiUrl}/absence-justifications/hr/${justificationId}/reject`, null, { params });
  }

  bulkApproveJustifications(justificationIds: number[], comments: string): Observable<any> {
    const body = { justificationIds, comments };
    return this.http.put(`${this.apiUrl}/absence-justifications/hr/bulk-approve`, body);
  }

  bulkRejectJustifications(justificationIds: number[], comments: string): Observable<any> {
    const body = { justificationIds, comments };
    return this.http.put(`${this.apiUrl}/absence-justifications/hr/bulk-reject`, body);
  }

  // ================= EMPLOYEE ENDPOINTS =================
  
  getMyAbsences(): Observable<AbsenceRecord[]> {
    return this.http.get<AbsenceRecord[]>(`${this.apiUrl}/absences/employee/my-absences`);
  }

  getMyUnjustifiedAbsences(): Observable<AbsenceRecord[]> {
    return this.http.get<AbsenceRecord[]>(`${this.apiUrl}/absences/employee/my-unjustified`);
  }

  getMyAbsenceStatistics(month?: number, year?: number): Observable<any> {
    let params = new HttpParams();
    if (month) params = params.set('month', month.toString());
    if (year) params = params.set('year', year.toString());
    
    return this.http.get(`${this.apiUrl}/absences/employee/my-statistics`, { params });
  }

  getMyJustifications(): Observable<AbsenceJustification[]> {
    return this.http.get<AbsenceJustification[]>(`${this.apiUrl}/absence-justifications/employee/my-justifications`);
  }

  submitJustification(absenceDate: string, reason: string, document?: File): Observable<AbsenceJustification> {
    const formData = new FormData();
    formData.append('absenceDate', absenceDate);
    formData.append('reason', reason);
    if (document) {
      formData.append('document', document);
    }
    
    return this.http.post<AbsenceJustification>(`${this.apiUrl}/absence-justifications/employee/submit`, formData);
  }
}