import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, map } from 'rxjs';
import { AuthService } from './auth-service';

@Injectable({
  providedIn: 'root'
})
export class PermissionService {
  private userPermissionsSubject = new BehaviorSubject<string[]>([]);
  public userPermissions$ = this.userPermissionsSubject.asObservable();

  constructor(private authService: AuthService) {
   
    this.authService.currentUserAuthorities$.subscribe(authorities => {
      if (authorities) {
        this.userPermissionsSubject.next(authorities);
      } else {
        this.userPermissionsSubject.next([]);
      }
    });
  }

  hasPermission(permission: string): Observable<boolean> {
    return this.userPermissions$.pipe(
      map(permissions => permissions.includes(permission))
    );
  }

  hasPermissionSync(permission: string): boolean {
    return this.userPermissionsSubject.value.includes(permission);
  }

  hasAnyPermission(permissions: string[]): Observable<boolean> {
    return this.userPermissions$.pipe(
      map(userPermissions => 
        permissions.some(permission => userPermissions.includes(permission))
      )
    );
  }

  canAccessChatbot(): Observable<boolean> {
    return this.hasPermission('CHATBOT_ACCESS');
  }

  canAccessContractManagement(): Observable<boolean> {
    return this.hasPermission('CONTRACTS_ACCESS');
  }

  canAccessUserManagement(): Observable<boolean> {
    return this.hasPermission('ADMIN');
  }

  canAccessDepartmentPosition(): Observable<boolean> {
    return this.hasPermission('DEPARTMENTS_ACCESS');
  }

  canAccessHREmployeeProfile(): Observable<boolean> {
    return this.hasPermission('EMPLOYEE_PROFILES_ACCESS');
  }

  canAccessEmployeeProfile(): Observable<boolean> {
    return this.hasPermission('EMPLOYEE_PROFILES_ACCESS');
  }

  canAccessChat(): Observable<boolean> {
    return this.hasPermission('CONVERSATIONS_ACCESS');
  }

  getCurrentPermissions(): string[] {
    return this.userPermissionsSubject.value;
  }
}