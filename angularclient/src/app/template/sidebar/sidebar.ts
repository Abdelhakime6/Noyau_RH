import { Component, HostListener, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/service/auth-service';
import { PermissionService } from '../../core/service/permission-service'
import { LayoutService } from '../layout';
import { Subscription, combineLatest, map, Observable, startWith } from 'rxjs';

interface SidebarItem {
  label: string;
  icon: string;
  route: string;
  permission?: string; 
}

interface SidebarSection {
  title: string;
  items: SidebarItem[];
}

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './sidebar.html',
  styleUrls: ['./sidebar.css']
})
export class SidebarComponent implements OnInit, OnDestroy {
  sidebarSections: SidebarSection[] = [];
  visibleSections$!: Observable<SidebarSection[]>;
  isOpen = true;
  isMobile = false;
  private subscription: Subscription = new Subscription();

  constructor(
    public authService: AuthService,
    private permissionService: PermissionService,
    private router: Router,
    private layoutService: LayoutService
  ) {
    this.checkMobile();
    
    this.subscription.add(
      this.layoutService.getSidebarState().subscribe(state => {
        this.isOpen = state;
      })
    );
  }

  ngOnInit() {
    this.loadSidebarItems();
    this.setupVisibleSections();
  }

  @HostListener('window:resize', ['$event'])
  onResize(event: any) {
    this.checkMobile();
  }

  private checkMobile(): void {
    this.isMobile = window.innerWidth <= 768;
    
    if (this.isMobile && this.isOpen) {
      this.layoutService.toggleSidebar();
    }
  }

  private loadSidebarItems(): void {
    const allSidebarItems = {
      admin: [
        {
          title: 'Main',
          items: [
            { 
              label: 'Accueil', 
              icon: 'dashboard', 
              route: '/app-admin-main/admin-dashboard',
              permission: 'ADMIN'
            },
            { 
              label: 'Gestion Utilisateurs', 
              icon: 'people', 
              route: '/app-admin-main/app-users-mng',
              permission: 'ADMIN'
            },
            {
              
              label: 'Gestion Permissions', 
              icon: 'people', 
              route: '/app-admin-main/app-permissions-management',
              permission: 'ADMIN'
            }
          
          ]
        },
        {
          title: 'Configuration',
          items: [
            { 
              label: 'Paramètres', 
              icon: 'settings', 
              route: '/app-admin-main/app-settings'
              
            },
            { 
              label: 'Documentation', 
              icon: 'assessment', 
              route: '/app-admin-main/docs'
            }
          ]
        }
      ],
      hr: [
        {
          title: 'Ressources Humaines',
          items: [
            { 
              label: 'Accueil', 
              icon: 'dashboard', 
              route: '/app-rh-main/hr-dashboard',
              permission: 'HR'
            },
            { 
              label: 'Employés', 
              icon: 'people', 
              route: '/app-rh-main/app-hr-employee-profile',
              permission: 'EMPLOYEE_PROFILES_ACCESS'
            },
            { 
              label: 'Départements', 
              icon: 'work', 
              route: '/app-rh-main/app-department-position',
              permission: 'DEPARTMENTS_ACCESS'
            }
            
          ]
        },
        {
          title: 'Gestion',
          items: [
            { 
              label: 'Contrats', 
              icon: 'description', 
              route: '/app-rh-main/app-contract-management',
              permission: 'CONTRACTS_ACCESS'
            },
            { 
              label: 'Absence', 
              icon: 'punch_clock', 
              route: '/app-rh-main/app-absence',
              permission: 'ABSENCES_ACCESS'
            },
            { 
              label: 'Congés', 
              icon: 'event_busy', 
              route: '/app-rh-main/app-conge-list',
              permission: 'LEAVE_ACCESS'
            },
            { 
              label: 'Paie', 
              icon: 'attach_money', 
              route: '/app-rh-main/app-payroll',
              permission:'PAYROLL_ACCESS'
            }
          ]
        },
         {
          title: 'Configuration',
          items: [
            { 
              label: 'Paramètres', 
              icon: 'settings', 
              route: '/app-rh-main/app-settings'
              
            },
            { 
              label: 'Documentation', 
              icon: 'assessment', 
              route: '/app-rh-main/docs'
            }
          ]
        }
      ],
      employee: [
        {
          title: 'Mon espace',
          items: [
            { 
              label: 'Accueil', 
              icon: 'dashboard', 
              route: '/app-employe-main/employee-dashboard',
              permission: 'EMPLOYEE'
            },
            { 
              label: 'Mes congés', 
              icon: 'event_busy', 
              route: '/app-employe-main/app-conge-form',
              permission:'LEAVE_ACCESS'
              
            }
           
          ]
        },
        {
          title: 'Personnel',
          items: [
            { 
              label: 'Mon profil', 
              icon: 'person', 
              route: '/app-employe-main/app-emp-employee-profile',
              permission: 'EMPLOYEE_PROFILES_ACCESS'
            },
            { 
              label: 'Mes documents', 
              icon: 'folder', 
              route: '/app-employe-main/app-contract-management',
              permission: 'ACCESS_CONTRACT_MANAGEMENT'
            },
            { 
              label: 'Absence', 
              icon: 'punch_clock', 
              route: '/app-employe-main/app-absence',
              permission:'ABSENCES_ACCESS'
           
            },
             { 
              label: 'Paie', 
              icon: 'attach_money', 
              route: '/app-employe-main/app-payroll',
              permission:'PAYROLL_ACCESS'
           
            },

            { 
              label: 'Départements', 
              icon: 'work', 
              route: '/app-employe-main/app-department-position',
              permission: 'DEPARTMENTS_ACCESS'
            },
            
          ],},{
           
          title: 'Configuration',
          items: [
            { 
              label: 'Paramètres', 
              icon: 'settings', 
              route: '/app-employe-main/app-settings'
              
            },
            { 
              label: 'Documentation', 
              icon: 'assessment', 
              route: '/app-rh-main/docs'
            }
          ]
        
        }
      ]
    };

    if (this.authService.hasAuthority('ADMIN')) {
      this.sidebarSections = allSidebarItems.admin;
    } else if (this.authService.hasAuthority('HR')) {
      this.sidebarSections = allSidebarItems.hr;
    } else if (this.authService.hasAuthority('EMPLOYEE')) {
      this.sidebarSections = allSidebarItems.employee;
    }
  }

  private setupVisibleSections() {
    this.visibleSections$ = combineLatest([
      this.permissionService.userPermissions$.pipe(startWith([] as String[])),
      this.authService.currentUserAuthorities$.pipe(startWith([] as String[]))
    ]).pipe(
      map(([permissions, authorities]) => {
        console.log('Current permissions:', permissions);
        console.log('Current authorities:', authorities);
        
        if (!permissions || !authorities) return [];
        
        return this.sidebarSections.map(section => ({
          ...section,
          items: section.items.filter(item => {
            if (!item.permission) return true;
            
            const hasPermission = permissions.includes(item.permission) || 
                                authorities.includes(item.permission);
            
            console.log(`Item ${item.label} - Required: ${item.permission}, Has: ${hasPermission}`);
            return hasPermission;
          })
        })).filter(section => section.items.length > 0); 
      })
    );
  }

  refreshPermissions(): void {
    console.log('Refreshing permissions...');
    this.permissionService.getCurrentPermissions();
    this.authService.getCurrentUser();
  }

  navigate(route: string): void {
    this.router.navigate([route]);
    
    if (this.isMobile && this.isOpen) {
      this.layoutService.toggleSidebar();
    }
  }

  closeSidebar(): void {
    if (this.isMobile) {
      this.layoutService.toggleSidebar();
    }
  }

  getUserInitials(): string {
    const user = this.authService.getCurrentUser();
    if (!user) return 'NH';
    return `${user.prenom?.[0] ?? 'N'}${user.nom?.[0] ?? 'H'}`.toUpperCase();
  }

  getCurrentUserName(): string {
    const user = this.authService.getCurrentUser();
    if (!user) return 'Unknown User';
    return `${user.prenom || ''} ${user.nom || ''}`.trim();
  }

  getCurrentUserRole(): string {
    if (this.authService.hasAuthority('ADMIN')) return 'Administrateur';
    if (this.authService.hasAuthority('HR')) return 'Manager RH';
    if (this.authService.hasAuthority('EMPLOYEE')) return 'Employee';
    return 'User';
  }

  ngOnDestroy(): void {
    this.subscription.unsubscribe();
  }
}