import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, map } from 'rxjs/operators';

export interface AuditLog {
  id: number;
  action: string;
  username: string;
  timestamp: string;
  details?: string;
}

export interface AuditLogFilter {
  startDate?: string;
  endDate?: string;
  username?: string;
  action?: string;
  page?: number;
  size?: number;
}

@Injectable({
  providedIn: 'root'
})
export class AuditService {
  private readonly API_BASE_URL = 'http://localhost:8080/api/admin/audit';

  constructor(private http: HttpClient) {}

  getAuditLogs(filter?: AuditLogFilter): Observable<AuditLog[]> {
    let params = new URLSearchParams();
    
    if (filter) {
      if (filter.startDate) params.append('startDate', filter.startDate);
      if (filter.endDate) params.append('endDate', filter.endDate);
      if (filter.username) params.append('username', filter.username);
      if (filter.action) params.append('action', filter.action);
      if (filter.page !== undefined) params.append('page', filter.page.toString());
      if (filter.size !== undefined) params.append('size', filter.size.toString());
    }

    const queryString = params.toString();
    const url = queryString ? `${this.API_BASE_URL}/logs?${queryString}` : `${this.API_BASE_URL}/logs`;

    return this.http.get<AuditLog[]>(url).pipe(
      catchError(this.handleError)
    );
  }

  downloadAuditLogs(): Observable<Blob> {
    const headers = new HttpHeaders({
      'Accept': 'text/csv'
    });

    return this.http.get(`${this.API_BASE_URL}/download`, {
      headers,
      responseType: 'blob'
    }).pipe(
      catchError(this.handleError)
    );
  }

  getAuditStatistics(): Observable<any> {
    return this.http.get(`${this.API_BASE_URL}/statistics`).pipe(
      catchError(this.handleError)
    );
  }

  clearOldLogs(beforeDate: string): Observable<any> {
    return this.http.delete(`${this.API_BASE_URL}/clear`, {
      params: { beforeDate }
    }).pipe(
      catchError(this.handleError)
    );
  }

  downloadAuditFile(): void {
    this.downloadAuditLogs().subscribe({
      next: (blob) => {
        this.triggerDownload(blob, 'audit-logs.csv');
      },
      error: (error) => {
        console.error('Error downloading audit logs:', error);
        throw error;
      }
    });
  }

  private triggerDownload(blob: Blob, filename: string): void {
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = filename;
    link.style.display = 'none';
    
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    
    window.URL.revokeObjectURL(url);
  }

  private handleError(error: any): Observable<never> {
    console.error('Audit service error:', error);
    
    let errorMessage = 'An error occurred while processing your request.';
    
    if (error.error instanceof ErrorEvent) {
      errorMessage = `Client Error: ${error.error.message}`;
    } else {
      errorMessage = `Server Error: ${error.status} - ${error.message}`;
      
      switch (error.status) {
        case 403:
          errorMessage = 'Access denied. You do not have permission to view audit logs.';
          break;
        case 404:
          errorMessage = 'Audit logs not found.';
          break;
        case 500:
          errorMessage = 'Internal server error. Please try again later.';
          break;
      }
    }
    
    return throwError(() => new Error(errorMessage));
  }
}