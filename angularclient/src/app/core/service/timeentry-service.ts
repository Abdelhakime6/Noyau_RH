import { Injectable, Inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

const API_BASE = (typeof window !== 'undefined' && (window as any).__API_URL__) || 'http://localhost:8080';

@Injectable({ providedIn: 'root' })
export class TimeTrackingService {
  private baseUrl = `${API_BASE}/api/time`;
  // Si tu utilises environment:
  // private baseUrl = `${environment.apiUrl}/api/time`;

  constructor(private http: HttpClient) {}

  checkIn(): Observable<string> {
    return this.http.post(`${this.baseUrl}/checkin`, {}, { responseType: 'text' });
  }

  checkOut(): Observable<string> {
    return this.http.post(`${this.baseUrl}/checkout`, {}, { responseType: 'text' });
  }

  getHistory(): Observable<string[]> {
    return this.http.get<string[]>(`${this.baseUrl}/history`);
  }
}