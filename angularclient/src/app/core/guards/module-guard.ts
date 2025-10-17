import { Injectable } from '@angular/core';
import { CanActivate, ActivatedRouteSnapshot, Router } from '@angular/router';
import { Observable, map, take } from 'rxjs';
import { PermissionService } from '../service/permission-service';

@Injectable({
  providedIn: 'root'
})
export class ModuleGuard implements CanActivate {
  
  constructor(
    private permissionService: PermissionService,
    private router: Router
  ) {}

  canActivate(route: ActivatedRouteSnapshot): Observable<boolean> {
    const requiredPermission = route.data['permission'] as string;
    
    if (!requiredPermission) {
      return new Observable(observer => observer.next(true));
    }

    return this.permissionService.hasPermission(requiredPermission).pipe(
      take(1),
      map(hasPermission => {
        if (!hasPermission) {
          this.redirectToAllowedDashboard();
          return false;
        }
        return true;
      })
    );
  }

  private redirectToAllowedDashboard() {
    const permissions = this.permissionService.getCurrentPermissions();
    
    if (permissions.includes('ADMIN')) {
      this.router.navigate(['/app-admin-main/admin-dashboard']);
    } else if (permissions.includes('HR')) {
      this.router.navigate(['/app-rh-main/hr-dashboard']);
    } else if (permissions.includes('EMPLOYEE')) {
      this.router.navigate(['/app-employe-main/employee-dashboard']);
    } else {
      this.router.navigate(['/login']);
    }
  }
}