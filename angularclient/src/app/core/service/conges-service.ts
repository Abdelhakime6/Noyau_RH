import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

const CONGE_API_URL = 'http://localhost:8080/api/conges';

export interface Conge {
  id: number;
  employeId: number;
  typeConge: string;
  dateDebut: Date;
  dateFin: Date;
  motif: string;
  statut: 'EN_ATTENTE' | 'APPROUVE' | 'REJETE';
  commentaireManager?: string;
  createdAt: Date;
  updatedAt: Date;
  employe?: {
    id: number;
    nom: string;
    prenom: string;
    email: string;
  };
}

export interface CreateCongeRequest {
  typeConge: string;
  dateDebut: string;
  dateFin: string;
  motif: string;
  employeId: number;
}

export interface UpdateCongeRequest {
  typeConge?: string;
  dateDebut?: string;
  dateFin?: string;
  motif?: string;
}

export interface ApproveCongeRequest {
  statut: 'APPROUVE' | 'REJETE';
  commentaireManager?: string;
}

export interface RejectCongeRequest {
  statut: 'REJETE';
  commentaireManager?: string;
}

export interface CongeStats {
  totalConges: number;
  congesEnAttente: number;
  congesApprouves: number;
  congesRejetes: number;
  soldeConges: number;
}

@Injectable({
  providedIn: 'root'
})
export class CongeService {
  constructor(private http: HttpClient) { }

  getMyConges(): Observable<Conge[]> {
    return this.http.get<Conge[]>(`${CONGE_API_URL}/mes-demande`);
  }

  getAllConges(): Observable<Conge[]> {
    return this.http.get<Conge[]>(`${CONGE_API_URL}`);
  }

  getCongeById(id: number): Observable<Conge> {
    return this.http.get<Conge>(`${CONGE_API_URL}/${id}`);
  }

  createConge(congeRequest: CreateCongeRequest): Observable<Conge> {
    return this.http.post<Conge>(`${CONGE_API_URL}`, congeRequest);
  }

  updateConge(id: number, congeRequest: UpdateCongeRequest): Observable<Conge> {
    return this.http.put<Conge>(`${CONGE_API_URL}/${id}`, congeRequest);
  }

  deleteConge(id: number): Observable<void> {
    return this.http.delete<void>(`${CONGE_API_URL}/${id}`);
  }

  approveConge(id: number): Observable<Conge> {
    return this.http.put<Conge>(`${CONGE_API_URL}/${id}/valider`, {});
  }

  rejectConge(id: number): Observable<Conge> {
    return this.http.put<Conge>(`${CONGE_API_URL}/${id}/rejeter`, {});
  }

  getCongeStats(): Observable<CongeStats> {
    return this.http.get<CongeStats>(`${CONGE_API_URL}/stats`);
  }

  getPendingConges(): Observable<Conge[]> {
    return this.http.get<Conge[]>(`${CONGE_API_URL}/pending`);
  }

  getCongesByPeriod(startDate: string, endDate: string): Observable<Conge[]> {
    return this.http.get<Conge[]>(`${CONGE_API_URL}/period`, { params: { startDate, endDate } });
  }

  getCongeTypes(): Observable<string[]> {
    return this.http.get<string[]>(`${CONGE_API_URL}/types`);
  }

  calculateCongeDays(dateDebut: Date, dateFin: Date): number {
    const start = new Date(dateDebut);
    const end = new Date(dateFin);
    const diffTime = Math.abs(end.getTime() - start.getTime());
    return Math.ceil(diffTime / (1000 * 60 * 60 * 24)) + 1;
  }

  validateCongePeriod(dateDebut: Date, dateFin: Date): { isValid: boolean; message?: string } {
    const start = new Date(dateDebut);
    const end = new Date(dateFin);
    const today = new Date();
    
    if (start < today) return { isValid: false, message: 'La date de début ne peut pas être dans le passé' };
    if (end < start) return { isValid: false, message: 'La date de fin ne peut pas être avant la date de début' };
    if (this.calculateCongeDays(start, end) > 30) return { isValid: false, message: 'La période de congé ne peut pas dépasser 30 jours' };
    
    return { isValid: true };
  }
}