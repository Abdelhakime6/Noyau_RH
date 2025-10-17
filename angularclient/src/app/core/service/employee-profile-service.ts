import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Department {
  id?: number;
  nom: string;
}

export interface EmployeeProfile {
  id?: number;
  userId?: number;
  nom?: string;
  prenom?: string;
  email?: string;
  tel?: string;
  address?: string;
  birthDate?: string;  
  nationalId?: string;
  emergencyContactPhone?: string;
  dateRec?: string;  
  department?: string;
  departmentEntity?: Department;
  position?: string;
  manager?: string;
  isManager?: boolean;
  salaireBase?: number; 
  status?: EmployeeStatus;
  competences?: string[];
  createdAt?: string;  
  updatedAt?: string;  
  matricule?: string;
  dateEmbauche?: string; 
  numeroSecuriteSociale?: string;
  situationFamiliale?: string;
  nombrePersonnesCharge?: number;
}

export interface EmployeeProfileDto {
  userId?: number;
  nom?: string;
  prenom?: string;
  email?: string;
  tel?: string;
  address?: string;
  birthDate?: string;
  nationalId?: string;
  emergencyContactPhone?: string;
  dateRec?: string;
  dateEmbauche?: string;  
  matricule?: string;     
  department?: string;
  position?: string;
  manager?: string;
  isManager?: boolean;
  salaireBase?: number;
  status?: EmployeeStatus;
  competences?: string[];
  numeroSecuriteSociale?: string; 
  situationFamiliale?: string;    
  nombrePersonnesCharge?: number;  
}

export enum EmployeeStatus {
  ACTIF = 'ACTIF',
  EN_CONGÉ = 'EN_CONGÉ',
  SUSPENDU = 'SUSPENDU',
  RADIÉ = 'RADIÉ',
  RETRAITÉ = 'RETRAITÉ'
}

@Injectable({
  providedIn: 'root'
})
export class EmployeeProfileService {
  private apiUrl = 'http://localhost:8080/api/employee-profile';

  constructor(private http: HttpClient) {}

  updateProfileByHR(userId: number, profileDto: EmployeeProfileDto): Observable<EmployeeProfile> {
    return this.http.put<EmployeeProfile>(`${this.apiUrl}/update/hr/${userId}`, profileDto);
  }

  updateProfileByEmployee(email: string, profileDto: EmployeeProfileDto): Observable<EmployeeProfile> {
    const params = new HttpParams().set('email', email);
    return this.http.put<EmployeeProfile>(`${this.apiUrl}/update/employee`, profileDto, { params });
  }

  getProfile(email: string): Observable<EmployeeProfile> {
    const params = new HttpParams().set('email', email);
    return this.http.get<EmployeeProfile>(`${this.apiUrl}/profile`, { params });
  }
  getAllManagers(): Observable<EmployeeProfile[]> {
  return this.http.get<EmployeeProfile[]>(`${this.apiUrl}/managers`);
}

  getAllProfiles(): Observable<EmployeeProfile[]> {
    return this.http.get<EmployeeProfile[]>(`${this.apiUrl}/all`);
  }

  completeProfileByHR(userId: number, profileDto: EmployeeProfileDto): Observable<EmployeeProfile> {
    return this.http.post<EmployeeProfile>(`${this.apiUrl}/complete/hr/${userId}`, profileDto);
  }

  completeProfileByEmployee(userId: number, profileDto: EmployeeProfileDto): Observable<EmployeeProfile> {
    return this.http.post<EmployeeProfile>(`${this.apiUrl}/complete/employee/${userId}`, profileDto);
  }
}