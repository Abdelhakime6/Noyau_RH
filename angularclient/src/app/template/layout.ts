import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';

@Injectable({ 
  providedIn: 'root' 
})
export class LayoutService {
  private sidebarOpen$ = new BehaviorSubject<boolean>(
    this.getInitialSidebarState()
  );

  constructor() {
    // Listen for window resize to handle responsive behavior
    if (typeof window !== 'undefined') {
      window.addEventListener('resize', () => {
        if (window.innerWidth <= 768 && this.sidebarOpen$.value) {
          this.sidebarOpen$.next(false);
        }
      });
    }
  }

  private getInitialSidebarState(): boolean {
    // Close sidebar by default on mobile devices
    if (typeof window !== 'undefined') {
      return window.innerWidth > 768;
    }
    return true;
  }

  toggleSidebar(): void {
    const currentState = this.sidebarOpen$.value;
    this.sidebarOpen$.next(!currentState);
    
    // Save state to localStorage for persistence (optional)
    if (typeof localStorage !== 'undefined') {
      localStorage.setItem('sidebarOpen', (!currentState).toString());
    }
  }

  setSidebarState(isOpen: boolean): void {
    this.sidebarOpen$.next(isOpen);
    
    // Save state to localStorage for persistence (optional)
    if (typeof localStorage !== 'undefined') {
      localStorage.setItem('sidebarOpen', isOpen.toString());
    }
  }

  getSidebarState(): Observable<boolean> {
    return this.sidebarOpen$.asObservable();
  }

  getCurrentSidebarState(): boolean {
    return this.sidebarOpen$.value;
  }

  closeSidebar(): void {
    this.setSidebarState(false);
  }

  openSidebar(): void {
    this.setSidebarState(true);
  }
}