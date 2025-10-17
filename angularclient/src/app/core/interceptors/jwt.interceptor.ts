import { HttpInterceptorFn } from '@angular/common/http';
import { AuthService } from '../service/auth-service';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { throwError, catchError } from 'rxjs';

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
    const authService = inject(AuthService);
    const router = inject(Router);
    
    console.log('=== JWT INTERCEPTOR ===');
    console.log('Request URL:', req.url);
    console.log('Request Method:', req.method);
    
    const token = authService.getToken();
    console.log('Token retrieved:', token ? `YES (length: ${token.length})` : 'NO');
    
    if (token && authService.isTokenExpired(token)) {
        console.log('Token is expired, logging out');
        authService.logout();
        router.navigate(['/login']);
        return throwError(() => new Error('Token expired'));
    }
    
    if (token) {
        console.log('Adding Authorization header with token');
        const cloned = req.clone({
            headers: req.headers.set('Authorization', `Bearer ${token}`)
        });
        
        // Log the headers being sent
        console.log('Request headers:', cloned.headers.keys());
        console.log('Authorization header:', cloned.headers.get('Authorization')?.substring(0, 50) + '...');
        
        return next(cloned).pipe(
            catchError(err => {
                console.log('HTTP Error occurred:', err.status, err.statusText);
                console.log('Error details:', err);
                
                if (err.status === 401) {
                    console.log('401 Unauthorized - logging out');
                    authService.logout();
                    router.navigate(['/login']);
                } else if (err.status === 403) {
                    console.log('403 Forbidden - check permissions');
                    console.log('Current user permissions:', authService.getCurrentUser()?.permissions);
                }
                return throwError(() => err);
            })
        );
    } else {
        console.log('No token found, proceeding without Authorization header');
    }
    
    return next(req);
};