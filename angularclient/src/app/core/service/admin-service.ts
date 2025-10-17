import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {User,UserPermissionsDto,UpdateUserPermissionsRequest, PermissionDto} from '../../models/models';

const ADMIN_API_URL = 'http://localhost:8080/api/admin';

export interface CreateUserRequest {
  nom: string;
  prenom: string;
  email: string;
  userTypeId: number;
  isActive?: boolean;
}

export interface ImportResponse {
  message: string;
  importedCount: number;
  importedUsers: User[];
}

export interface UpdateUserRequest {
  nom: string;
  prenom: string;
  email: string;
  userTypeId: number;
  isActive?: boolean;
}

export interface PasswordResetResponse {
  message: string;
  userId: string;
}

@Injectable({
  providedIn: 'root'
})
export class AdminService {
  constructor(private http: HttpClient) { }

  getAllUsers(): Observable<User[]> {
    return this.http.get<User[]>(`${ADMIN_API_URL}/users`);
  }

  getUserById(id: number): Observable<User> {
    return this.http.get<User>(`${ADMIN_API_URL}/users/${id}`);
  }

  createUser(userRequest: CreateUserRequest): Observable<User> {
    return this.http.post<User>(`${ADMIN_API_URL}/users`, userRequest);
  }

  updateUser(id: number, userRequest: UpdateUserRequest): Observable<User> {
    return this.http.put<User>(`${ADMIN_API_URL}/users/${id}`, userRequest);
  }

  toggleUserStatus(id: number): Observable<User> {
    return this.http.patch<User>(`${ADMIN_API_URL}/users/${id}/status`, {});
  }

  resetUserPassword(id: number): Observable<PasswordResetResponse> {
    return this.http.post<PasswordResetResponse>(`${ADMIN_API_URL}/users/${id}/reset-password`, {});
  }

  deleteUser(id: number): Observable<void> {
    return this.http.delete<void>(`${ADMIN_API_URL}/users/${id}`);
  }



importUsers(file: File): Observable<ImportResponse> {
  const formData = new FormData();
  formData.append('file', file);
  return this.http.post<ImportResponse>(`${ADMIN_API_URL}/users/import`, formData);
}

getSupportedImportTypes(): Observable<string[]> {
  return this.http.get<string[]>(`${ADMIN_API_URL}/users/import/supported-types`);
}

getUserPermissions(userId: number): Observable<UserPermissionsDto> {
  return this.http.get<UserPermissionsDto>(`${ADMIN_API_URL}/users/${userId}/permissions`);
}

updateUserPermissions(userId: number, request: UpdateUserPermissionsRequest): Observable<UserPermissionsDto> {
  return this.http.put<UserPermissionsDto>(`${ADMIN_API_URL}/users/${userId}/permissions`, request);
}

getAllPermissions(): Observable<PermissionDto[]> {
  return this.http.get<PermissionDto[]>(`${ADMIN_API_URL}/permissions`);
}

}