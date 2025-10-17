import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ContractRequest {
  employeeId: number;
  NomEntreprise: string;
  AddresseEntreprise: string;
  contractType: string; // 'CDI' | 'CDD' | 'STAGE'
  dateDebut: string; 
  dateFin?: string; 
  salaire: number;
  periodeEssaiMois: number;
  congeAnnuel: number;
  clausesSpeciales?: string;
  location: string;
}

export interface Contract {
  id: number;
  employee: any;
  contractType: string;
   NomEntreprise: string;
  AddresseEntreprise: string;
  dateDebut: string;
  dateFin?: string;
  salaire: number;
  periodeEssaiMois: number;
  conge_annuel: number;
  clauses_speciales?: string;
  location: string;
  pdfFilePath: string;
}

export interface ContractListItem {
  id: number;
  employeeName: string;
  employeeMatricule: string;
  contractType: string;
  dateDebut: string;
  dateFin?: string;
  status: string;
}

@Injectable({
  providedIn: 'root'
})
export class ContractService {
  private baseUrl = 'http://localhost:8080/api/contracts';

  constructor(private http: HttpClient) { }

  createContract(contractRequest: ContractRequest): Observable<Contract> {
    return this.http.post<Contract>(`${this.baseUrl}/create`, contractRequest);
  }

  getContractByEmployeeId(employeeId: number): Observable<Contract> {
    return this.http.get<Contract>(`${this.baseUrl}/employee/${employeeId}`);
  }

  // FIX: Add missing methods that are used in the component
  getAllContracts(): Observable<ContractListItem[]> {
    return this.http.get<ContractListItem[]>(`${this.baseUrl}/all`);
  }

  getContractById(contractId: number): Observable<Contract> {
    return this.http.get<Contract>(`${this.baseUrl}/contract/${contractId}`);
  }

  // FIX: Add update method (you'll need to implement this endpoint in your backend)
  updateContract(contractId: number, contractRequest: ContractRequest): Observable<Contract> {
    return this.http.put<Contract>(`${this.baseUrl}/${contractId}`, contractRequest);
  }

  // FIX: Add delete method (you'll need to implement this endpoint in your backend)
  deleteContract(contractId: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${contractId}`);
  }

  downloadContractPdf(contractId: number): Observable<HttpResponse<Blob>> {
    const headers = new HttpHeaders({
      'Accept': 'application/pdf'
    });

    return this.http.get(`${this.baseUrl}/${contractId}/download`, {
      headers: headers,
      responseType: 'blob',
      observe: 'response'
    });
  }

  viewContractPdf(contractId: number): Observable<Blob> {
    const headers = new HttpHeaders({
      'Accept': 'application/pdf'
    });

    return this.http.get(`${this.baseUrl}/${contractId}/view`, {
      headers: headers,
      responseType: 'blob'
    });
  }
}