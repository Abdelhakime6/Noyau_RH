import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { User } from '../../../models/models';
import { AdminService, CreateUserRequest, UpdateUserRequest } from '../../../core/service/admin-service';
import { AuditService } from '../../../core/service/log-service';
import { PermissionService } from '../../../core/service/permission-service';
import { CommonModule } from '@angular/common';
import { HttpClientModule } from '@angular/common/http';
import { NgIf } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { TranslatePipe } from '../../../core/pipes/translate.pipe';
import { TranslationService } from '../../../core/service/translation-service';

interface DashboardStats {
  totalUsers: number;
  activeUsers: number;
  inactiveUsers: number;
  auditLogsCount: number;
  recentActivity: any[];
}

interface QuickAction {
  title: string;
  description: string;
  icon: string;
  action: () => void;
  color: string;
  permission?: string;
}

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    HttpClientModule,
    NgIf,
    FormsModule,
    ReactiveFormsModule,
  TranslatePipe  ],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.css'
})
export class AdminDashboard implements OnInit {
  stats: DashboardStats = {
    totalUsers: 0,
    activeUsers: 0,
    inactiveUsers: 0,
    auditLogsCount: 0,
    recentActivity: []
  };

  quickActions: QuickAction[] = [];
  loading = false;
  error: string | null = null;

  showCreateUserForm = false;
  showImportUsersDialog = false;
  createUserForm: FormGroup;
  selectedFile: File | null = null;

  constructor(
    private router: Router,
    private adminService: AdminService,
    private auditService: AuditService,
    private permissionService: PermissionService,
    private fb: FormBuilder
  ) {
    this.createUserForm = this.fb.group({
      nom: ['', [Validators.required, Validators.minLength(2)]],
      prenom: ['', [Validators.required, Validators.minLength(2)]],
      email: ['', [Validators.required, Validators.email]],
      userTypeId: [1, [Validators.required]],
      isActive: [true]
    });
  }

  ngOnInit(): void {
    this.loadDashboardData();
    this.initializeQuickActions();
  }

  private async loadDashboardData(): Promise<void> {
    this.loading = true;
    this.error = null;

    try {
      // Load users data
      const users = await this.adminService.getAllUsers().toPromise();
      if (users) {
        this.stats.totalUsers = users.length;
        this.stats.activeUsers = users.filter(u => u.isActive).length;
        this.stats.inactiveUsers = users.filter(u => !u.isActive).length;
      }

      try {
        const auditStats = await this.auditService.getAuditStatistics().toPromise();
        if (auditStats) {
          this.stats.auditLogsCount = auditStats.totalCount || 0;
        }
      } catch (auditError) {
        console.warn('Could not load audit statistics:', auditError);
      }

      try {
        const recentLogs = await this.auditService.getAuditLogs({ page: 0, size: 5 }).toPromise();
        if (recentLogs) {
          this.stats.recentActivity = recentLogs.slice(0, 5);
        }
      } catch (activityError) {
        console.warn('Could not load recent activity:', activityError);
      }

    } catch (error) {
      console.error('Error loading dashboard data:', error);
      this.error = 'Failed to load dashboard data. Please try again.';
    } finally {
      this.loading = false;
    }
  }

  private initializeQuickActions(): void {
    this.quickActions = [
      {
        title: 'Create User',
        description: 'Add a new user to the system',
        icon: '👤',
        color: 'var(--primary-color)',
        action: () => this.openCreateUserForm(),
        permission: 'ACCESS_USER_MANAGEMENT'
      },
      {
        title: 'Import Users',
        description: 'Bulk import users from CSV/Excel',
        icon: '📁',
        color: 'var(--secondary-color)',
        action: () => this.openImportDialog(),
        permission: 'ACCESS_USER_MANAGEMENT'
      },
      {
        title: 'Download Audit Logs',
        description: 'Export audit logs as CSV',
        icon: '📊',
        color: 'var(--accent-color)',
        action: () => this.downloadAuditLogs()
      },
      {
        title: 'User Management',
        description: 'Manage all system users',
        icon: '⚙️',
        color: 'var(--info-color)',
        action: () => this.navigateToUsers(),
        permission: 'ACCESS_USER_MANAGEMENT'
      },
      {
        title: 'System Audit',
        description: 'View system activity logs',
        icon: '🔍',
        color: 'var(--warning-color)',
        action: () => this.navigateToAudit()
      },
      {
        title: 'Permissions',
        description: 'Manage user permissions',
        icon: '🛡️',
        color: 'var(--danger-color)',
        action: () => this.navigateToPermissions()
      }
    ];
  }

  // Quick Actions
  openCreateUserForm(): void {
    this.showCreateUserForm = true;
  }

  closeCreateUserForm(): void {
    this.showCreateUserForm = false;
    this.createUserForm.reset();
  }

  async createUser(): Promise<void> {
    if (this.createUserForm.valid) {
      try {
        const userData: CreateUserRequest = this.createUserForm.value;
        await this.adminService.createUser(userData).toPromise();
        this.closeCreateUserForm();
        this.loadDashboardData(); // Refresh stats
        // Show success message (you can add a toast service)
        alert('User created successfully!');
      } catch (error) {
        console.error('Error creating user:', error);
        alert('Failed to create user. Please try again.');
      }
    }
  }

  openImportDialog(): void {
    this.showImportUsersDialog = true;
  }

  closeImportDialog(): void {
    this.showImportUsersDialog = false;
    this.selectedFile = null;
  }

  onFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      this.selectedFile = file;
    }
  }

  async importUsers(): Promise<void> {
    if (this.selectedFile) {
      try {
        const result = await this.adminService.importUsers(this.selectedFile).toPromise();
        if (result) {
          alert(`Successfully imported ${result.importedCount} users!`);
          this.closeImportDialog();
          this.loadDashboardData(); // Refresh stats
        }
      } catch (error) {
        console.error('Error importing users:', error);
        alert('Failed to import users. Please check the file format and try again.');
      }
    }
  }

  downloadAuditLogs(): void {
    this.auditService.downloadAuditFile();
  }

  // Navigation methods
  navigateToUsers(): void {
    this.router.navigate(['/app-admin-main/app-users-mng']);
  }
  //to add
  navigateToAudit(): void {
    this.router.navigate(['/admin/audit']);
  }

  navigateToPermissions(): void {
    this.router.navigate(['/app-admin-main/app-permissions-management']);
  }

  // Utility methods
  canAccessAction(permission?: string): boolean {
    if (!permission) return true;
    return this.permissionService.hasPermissionSync(permission);
  }

  getFilteredQuickActions(): QuickAction[] {
    return this.quickActions.filter(action => this.canAccessAction(action.permission));
  }

  refresh(): void {
    this.loadDashboardData();
  }
}