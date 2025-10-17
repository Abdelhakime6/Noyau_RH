import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { Router } from '@angular/router';

const API_URL = 'http://localhost:8080/api/auth';

interface LoginResponse {
  token: string;
  id: number;
  email: string;
  nom: string;
  prenom: string;
  profileTypeId: number;
  permissions: string[];
  expiresIn: number;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private isAuthenticatedSubject = new BehaviorSubject<boolean>(false);
  private currentUserAuthoritiesSubject = new BehaviorSubject<string[] | null>(null);
  private currentUserSubject = new BehaviorSubject<any>(null);
  
  isAuthenticated$ = this.isAuthenticatedSubject.asObservable();
  currentUserAuthorities$ = this.currentUserAuthoritiesSubject.asObservable();
  currentUser$ = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient, private router: Router) {
    this.checkInitialAuthStatus();
  }

  private checkInitialAuthStatus() {
    const token = localStorage.getItem('token');
    if (token && !this.isTokenExpired(token)) {
        this.decodeAndSetUserInfo(token);
        this.isAuthenticatedSubject.next(true);
    } else {
        this.logout();
    }
  }

  isTokenExpired(token: string): boolean {
    try {
        const payload = JSON.parse(atob(token.split('.')[1]));
        // JWT exp is in seconds, Date.now() is in milliseconds
        return payload.exp < (Date.now() / 1000);
    } catch (e) {
        return true;
    }
  }

  private decodeAndSetUserInfo(token: string): void {
  try {
    const payload = JSON.parse(atob(token.split('.')[1]));
    console.log('Decoded token:', payload);
    
    const authorities = payload.authorities || [];
    
    // ✅ Update the subject with the actual authorities from token
    this.currentUserAuthoritiesSubject.next(authorities);
    
    // Get user info from localStorage
    const storedUserInfo = localStorage.getItem('userInfo');
    let userInfo = null;
    
    if (storedUserInfo) {
      userInfo = JSON.parse(storedUserInfo);
      // ✅ Ensure permissions in localStorage match token authorities
      userInfo.permissions = authorities;
      localStorage.setItem('userInfo', JSON.stringify(userInfo));
    } else {
      // Fallback to token data
      userInfo = {
        email: payload.sub,
        permissions: authorities  // ✅ Use authorities from token
      };
      localStorage.setItem('userInfo', JSON.stringify(userInfo));
    }
    
    this.currentUserSubject.next(userInfo);
    
    console.log('User authorities set:', authorities);
  } catch (e) {
    console.error('Token decoding error:', e);
    this.logout();
  }
}

  login(email: string, password: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${API_URL}/login`, { email, password }).pipe(
      tap({
        next: (response) => {
          console.log('Login response:', response);
          
          // Store token
          localStorage.setItem('token', response.token);
          
          // Store user info from response 
          const userInfo = {
            id : response.id,
            email: response.email,
            nom: response.nom,
            prenom: response.prenom,
            profileTypeId: response.profileTypeId,
            permissions: response.permissions
          };
          localStorage.setItem('userInfo', JSON.stringify(userInfo));
          
          // Update subjects
          this.isAuthenticatedSubject.next(true);
          this.currentUserAuthoritiesSubject.next(response.permissions);
          this.currentUserSubject.next({
            ...userInfo,
            authorities: response.permissions
          });
          
          console.log('Stored authorities:', response.permissions);
          
          // Redirect after successful login
          setTimeout(() => {
            this.redirectBasedOnAuthorities();
          }, 100);
        },
        error: (error) => {
          console.error('Login error:', error);
          this.logout();
        }
      })
    );
  }

  private redirectBasedOnAuthorities(): void {
    const authorities = this.currentUserAuthoritiesSubject.value;
    console.log('Redirecting with authorities:', authorities);
    
    if (!authorities || authorities.length === 0) {
      console.log('No authorities found, redirecting to login');
      this.router.navigate(['/login']);
      return;
    }

    if (authorities.includes('ADMIN')) {
      console.log('Redirecting to admin dashboard');
      this.router.navigate(['/app-admin-main']);
    } else if (authorities.includes('HR')) {
      console.log('Redirecting to HR main');
      this.router.navigate(['/app-rh-main']);
    } else if (authorities.includes('EMPLOYEE')) {
      console.log('Redirecting to employee dashboard');
      this.router.navigate(['/app-employe-main']);
    } else {
      console.log('Unknown authorities, redirecting to login');
      this.router.navigate(['/login']);
    }
  }

  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('userInfo');
    this.isAuthenticatedSubject.next(false);
    this.currentUserAuthoritiesSubject.next(null);
    this.currentUserSubject.next(null);
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  getCurrentUser(): any {
    const userInfo = localStorage.getItem('userInfo');
    return userInfo ? JSON.parse(userInfo) : null;
  }



 hasAuthority(authority: string): boolean {
  const subjectAuthorities = this.currentUserAuthoritiesSubject.value;
  
  const userInfo = this.getCurrentUser();
  const storedAuthorities = userInfo?.permissions || [];
  
  const hasAuth = (subjectAuthorities?.includes(authority)) || 
                 (storedAuthorities.includes(authority));
  
  return hasAuth;
}

  private loggedAuthorities: Set<string> = new Set();

  hasAnyAuthority(authorities: string[]): boolean {
    const userAuthorities = this.currentUserAuthoritiesSubject.value;
    if (!userAuthorities) return false;
    return authorities.some(auth => userAuthorities.includes(auth));
  }
}