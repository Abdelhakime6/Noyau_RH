import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Position {
  id?: number;
  titre: string;
  department?: {
    id: number;
    nom: string;
  };
}

@Injectable({
  providedIn: 'root'
})
export class PositionService {
  private apiUrl = 'http://localhost:8080/api/position';

  constructor(private http: HttpClient) {}

  getAllPositions(): Observable<Position[]> {
    return this.http.get<Position[]>(`${this.apiUrl}/all`);
  }

  createPosition(position: Position): Observable<Position> {
    return this.http.post<Position>(`${this.apiUrl}/create`, position);
  }

  createPositionInDepartment(titre: string, departmentId: number): Observable<Position> {
    return this.http.post<Position>(`${this.apiUrl}/create-in-department?titre=${titre}&departmentId=${departmentId}`, {});
  }

  updatePosition(id: number, position: Position): Observable<Position> {
    return this.http.put<Position>(`${this.apiUrl}/update/${id}`, position);
  }

  updatePositionTitle(id: number, newTitle: string): Observable<Position> {
    return this.http.put<Position>(`${this.apiUrl}/update-title/${id}?newTitle=${newTitle}`, {});
  }

  deletePosition(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/delete/${id}`);
  }

  getPositionById(id: number): Observable<Position> {
    return this.http.get<Position>(`${this.apiUrl}/${id}`);
  }

  getPositionByTitre(titre: string): Observable<Position> {
    return this.http.get<Position>(`${this.apiUrl}/titre/${titre}`);
  }

  getPositionsByDepartment(departmentId: number): Observable<Position[]> {
    return this.http.get<Position[]>(`${this.apiUrl}/department/${departmentId}`);
  }

  getPositionsByDepartmentName(departmentName: string): Observable<Position[]> {
    return this.http.get<Position[]>(`${this.apiUrl}/department/name/${departmentName}`);
  }

  deleteAllPositionsInDepartment(departmentId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/department/${departmentId}`);
  }

  countPositionsInDepartment(departmentId: number): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/count/department/${departmentId}`);
  }
}