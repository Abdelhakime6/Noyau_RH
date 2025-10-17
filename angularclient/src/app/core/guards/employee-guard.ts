import { Injectable } from '@angular/core';
import { CanActivate, Router } from '@angular/router';
import { AuthService } from '../service/auth-service';
import { map, take } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class EmployeeGuard implements CanActivate {

  constructor(private authService: AuthService, private router: Router) {}

  canActivate() {
    return this.authService.currentUserAuthorities$.pipe(
      take(1), 
      map(authorities => {
        if (authorities && (authorities.includes('EMPLOYEE') || authorities.includes('HR') || authorities.includes('ADMIN'))) {
          return true;
        } else {
          this.router.navigate(['/']);
          return false;
        }
      })
    );
  }
}