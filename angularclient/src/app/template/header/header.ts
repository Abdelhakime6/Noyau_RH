import { Component, HostListener, ElementRef,OnInit } from '@angular/core';
import { AuthService } from '../../core/service/auth-service';
import { RouterLink, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { PermissionService } from '../../core/service/permission-service';
import { LayoutService } from '../layout';
import { ChatbotService } from '../../core/service/chatbot-service';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [RouterLink, CommonModule],
  templateUrl: './header.html',
  styleUrl: './header.css'
})
export class Header {
  showUserDropdown = false;
  currentUserName = '';
  currentUserRole = '';
  hasChatAccess = false;
  hasChatbotAccess = false;
  



  constructor(
    public authService: AuthService, 
    private router: Router,
    private elementRef: ElementRef,
    private layoutService: LayoutService ,
    private chatbotService : ChatbotService,
    private permissionService : PermissionService
  ) {
    this.initializeUserData();
  }

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent): void {
    if (!this.elementRef.nativeElement.contains(event.target)) {
      this.showUserDropdown = false;
    }
  }

  ngOnInit():void{
    this.checkPermissions();
  }

  private initializeUserData(): void {
    const user = this.authService.getCurrentUser();
    if (user) {
      this.currentUserName = `${user.prenom} ${user.nom}`;
      this.determineUserRole();
    }
  }

   private checkPermissions(): void {
    this.permissionService.userPermissions$.subscribe(permissions => {
      this.hasChatAccess = permissions.includes('CONVERSATIONS_ACCESS');
      this.hasChatbotAccess = permissions.includes('CHATBOT_ACCESS');
    });
  }

  private determineUserRole(): void {
    if (this.authService.hasAuthority('ADMIN')) {
      this.currentUserRole = 'Admin';
    } else if (this.authService.hasAuthority('HR')) {
      this.currentUserRole = 'HR';
    } else if (this.authService.hasAuthority('EMPLOYEE')) {
      this.currentUserRole = 'Employee';
    }
  }

  toggleUserDropdown(event: Event): void {
    event.stopPropagation();
    this.showUserDropdown = !this.showUserDropdown;
  }

  getUserInitials(): string {
    const user = this.authService.getCurrentUser();
    if (!user) return '';
    return `${user.prenom?.[0] ?? ''}${user.nom?.[0] ?? ''}`.toUpperCase();
  }

  getDashboardRoute(): string {
    if (this.authService.hasAuthority('ADMIN')) return '/admin-dashboard';
    if (this.authService.hasAuthority('HR')) return '/hr-dashboard';
    if (this.authService.hasAuthority('EMPLOYEE')) return '/employee-dashboard';
    return '/login';
  }

  navigateToDashboard(): void {
    this.router.navigate([this.getDashboardRoute()]);
  }

  toggleSidebar(): void {
    this.layoutService.toggleSidebar(); 
  }
  openAssistant(): void {
  this.chatbotService.openChat();}

  logout(): void {
    this.authService.logout();
  }
}
