import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AdminService } from '../../../core/service/admin-service';
import { PermissionService } from '../../../core/service/permission-service';
import { User, UserPermissionsDto, PermissionDto } from '../../../models/models';
import { TranslationService } from '../../../core/service/translation-service';
import { TranslatePipe } from '../../../core/pipes/translate.pipe';

interface ProfileTypePermissions {
  profileTypeName: string;
  defaultPermissions: PermissionDto[];
  userCount: number;
}

interface UserPermissionSummary {
  user: User;
  totalAccessPermissions: number;
  additionalAccessPermissions: number;
  profileAccessPermissions: number;
}

@Component({
  selector: 'app-permissions-management',
  standalone: true,
  imports: [CommonModule, FormsModule, TranslatePipe],
  templateUrl: './permission-management.html',
  styleUrls: ['./permission-management.css']
})
export class PermissionsManagementComponent implements OnInit {

  users: User[] = [];
  profileTypes: ProfileTypePermissions[] = [];
  selectedUser: User | null = null;
  selectedUserPermissions: UserPermissionsDto | null = null;
  userPermissionSummaries: UserPermissionSummary[] = [];
  showProfiles = false;
  
  activeTab: 'overview' | 'users' | 'profiles' = 'overview';
  isLoading = false;
  error: string | null = null;
  successMessage: string | null = null;
  
  searchTerm = '';
  profileFilter = 'all';
  sortBy: 'name' | 'profile' | 'permissions' = 'name';
  sortOrder: 'asc' | 'desc' = 'asc';
  
  // User permissions modal
  showUserPermissionsModal = false;
  pendingAdditionalPermissions: number[] = [];

  constructor(
    private adminService: AdminService,
    private permissionService: PermissionService
  ) {}

  ngOnInit() {
    this.loadAllData();
  }

  loadAllData() {
    this.isLoading = true;
    this.error = null;
    
    this.adminService.getAllUsers().subscribe({
      next: (users) => {
        this.users = users;
        this.loadUserPermissionSummaries();
        this.loadProfileTypePermissions();
      },
      error: (err) => {
        this.error = 'Failed to load users';
        this.isLoading = false;
        console.error(err);
      }
    });
  }

  // Filter permissions to only show those ending with "_ACCESS"
  private filterAccessPermissions(permissions: PermissionDto[]): PermissionDto[] {
    return permissions.filter(p => p.action.endsWith('_ACCESS'));
  }

  loadUserPermissionSummaries() {
    const summaries: UserPermissionSummary[] = [];
    let completed = 0;
    
    this.users.forEach(user => {
      this.adminService.getUserPermissions(user.id).subscribe({
        next: (permissions) => {
          const profileAccessPermissions = this.filterAccessPermissions(permissions.profilePermissions);
          const additionalAccessPermissions = this.filterAccessPermissions(permissions.additionalPermissions);
          
          summaries.push({
            user,
            totalAccessPermissions: profileAccessPermissions.length + additionalAccessPermissions.length,
            additionalAccessPermissions: additionalAccessPermissions.length,
            profileAccessPermissions: profileAccessPermissions.length
          });
          completed++;
          
          if (completed === this.users.length) {
            this.userPermissionSummaries = summaries;
            this.isLoading = false;
          }
        },
        error: (err) => {
          console.error(`Error loading permissions for user ${user.id}:`, err);
          completed++;
          if (completed === this.users.length) {
            this.isLoading = false;
          }
        }
      });
    });
  }

  loadProfileTypePermissions() {
    const profileTypeIds = [...new Set(this.users.map(u => u.userTypeId))];
    
    profileTypeIds.forEach(typeId => {
      const userWithProfile = this.users.find(u => u.userTypeId === typeId);
      if (userWithProfile) {
        this.adminService.getUserPermissions(userWithProfile.id).subscribe({
          next: (permissions) => {
            const existingProfile = this.profileTypes.find(p => p.profileTypeName === permissions.profileTypeName);
            if (!existingProfile) {
              // Only store ACCESS permissions for profile types
              const accessPermissions = this.filterAccessPermissions(permissions.profilePermissions);
              this.profileTypes.push({
                profileTypeName: permissions.profileTypeName,
                defaultPermissions: accessPermissions,
                userCount: this.users.filter(u => u.userTypeId === typeId).length
              });
            }
          },
          error: (err) => console.error('Error loading profile permissions:', err)
        });
      }
    });
  }

  // Tab management
  setActiveTab(tab: 'overview' | 'users' | 'profiles') {
    this.activeTab = tab;
  }

  // User permissions management
  openUserPermissions(user: User) {
    this.selectedUser = user;
    this.isLoading = true;
    
    this.adminService.getUserPermissions(user.id).subscribe({
      next: (permissions) => {
        // Filter to only show ACCESS permissions
        permissions.profilePermissions = this.filterAccessPermissions(permissions.profilePermissions);
        permissions.additionalPermissions = this.filterAccessPermissions(permissions.additionalPermissions);
        permissions.availablePermissions = this.filterAccessPermissions(permissions.availablePermissions);
        
        this.selectedUserPermissions = permissions;
        this.pendingAdditionalPermissions = permissions.additionalPermissions.map(p => p.id);
        this.showUserPermissionsModal = true;
        this.isLoading = false;
      },
      error: (err) => {
        this.error = 'Failed to load user permissions';
        this.isLoading = false;
        console.error(err);
      }
    });
  }

  closeUserPermissions() {
    this.showUserPermissionsModal = false;
    this.selectedUser = null;
    this.selectedUserPermissions = null;
    this.pendingAdditionalPermissions = [];
  }

  addPermissionToUser(permissionId: number) {
    if (!this.pendingAdditionalPermissions.includes(permissionId)) {
      this.pendingAdditionalPermissions.push(permissionId);
      this.updateUIPermissions();
    }
  }

  removePermissionFromUser(permissionId: number) {
    this.pendingAdditionalPermissions = this.pendingAdditionalPermissions.filter(id => id !== permissionId);
    this.updateUIPermissions();
  }

  private updateUIPermissions() {
    if (!this.selectedUserPermissions) return;
   
    // Get all ACCESS permissions
    const allAccessPermissions = [
      ...this.selectedUserPermissions.profilePermissions,
      ...this.selectedUserPermissions.additionalPermissions,
      ...this.selectedUserPermissions.availablePermissions
    ].filter(p => p.action.endsWith('_ACCESS'));
   
    // Update additional permissions based on pending changes
    this.selectedUserPermissions.additionalPermissions = allAccessPermissions
      .filter(p => this.pendingAdditionalPermissions.includes(p.id) &&
                   !this.selectedUserPermissions!.profilePermissions.some(pp => pp.id === p.id));
   
    // Update available permissions (exclude profile permissions and currently selected additional permissions)
    const usedPermissionIds = [
      ...this.selectedUserPermissions.profilePermissions.map(p => p.id),
      ...this.pendingAdditionalPermissions
    ];
   
    this.selectedUserPermissions.availablePermissions = allAccessPermissions
      .filter(p => !usedPermissionIds.includes(p.id));
  }

  saveUserPermissions() {
    if (!this.selectedUser || !this.selectedUserPermissions) return;
    
    this.isLoading = true;
    
    const request = {
      additionalPermissionIds: this.pendingAdditionalPermissions
    };

    this.adminService.updateUserPermissions(this.selectedUser.id, request).subscribe({
      next: (updatedPermissions) => {
        // Filter the updated permissions to only show ACCESS permissions
        updatedPermissions.profilePermissions = this.filterAccessPermissions(updatedPermissions.profilePermissions);
        updatedPermissions.additionalPermissions = this.filterAccessPermissions(updatedPermissions.additionalPermissions);
        updatedPermissions.availablePermissions = this.filterAccessPermissions(updatedPermissions.availablePermissions);
        
        this.selectedUserPermissions = updatedPermissions;
        this.pendingAdditionalPermissions = updatedPermissions.additionalPermissions.map(p => p.id);
        this.successMessage = 'Permissions updated successfully';
        this.isLoading = false;
        
        // Refresh summaries
        this.loadUserPermissionSummaries();
        
        setTimeout(() => this.successMessage = null, 3000);
      },
      error: (err) => {
        this.error = 'Failed to update permissions';
        this.isLoading = false;
        console.error(err);
      }
    });
  }

  // Utility methods
  getFilteredUsers(): UserPermissionSummary[] {
    let filtered = this.userPermissionSummaries;
    
    // Apply search filter
    if (this.searchTerm) {
      filtered = filtered.filter(summary => 
        summary.user.nom.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        summary.user.prenom.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        summary.user.email.toLowerCase().includes(this.searchTerm.toLowerCase())
      );
    }
    
    // Apply profile filter
    if (this.profileFilter !== 'all') {
      filtered = filtered.filter(summary => 
        summary.user.userTypeId.toString() === this.profileFilter
      );
    }
    
    // Apply sorting
    filtered.sort((a, b) => {
      let aValue: any, bValue: any;
      
      switch (this.sortBy) {
        case 'name':
          aValue = `${a.user.prenom} ${a.user.nom}`;
          bValue = `${b.user.prenom} ${b.user.nom}`;
          break;
        case 'profile':
          aValue = a.user.userTypeId;
          bValue = b.user.userTypeId;
          break;
        case 'permissions':
          aValue = a.totalAccessPermissions;
          bValue = b.totalAccessPermissions;
          break;
        default:
          return 0;
      }
      
      if (this.sortOrder === 'asc') {
        return aValue > bValue ? 1 : -1;
      } else {
        return aValue < bValue ? 1 : -1;
      }
    });
    
    return filtered;
  }



  getProfileTypeName(typeId: number): string {
    if(typeId == 1) return "Admin"
    else if(typeId == 2) return "HR"
    else return "Employee"
  }

  getPermissionLabel(action: string): string {
    if (!action.endsWith('_ACCESS')) {
      return '';
    }
    
    const labels: { [key: string]: string } = {
      'CHATBOT_ACCESS': 'AI Chatbot Access',
      'CONTRACTS_ACCESS': 'Contract Management', 
      'CONVERSATIONS_ACCESS': 'Conversations',
      'DEPARTMENTS_ACCESS': 'Department Management',
      'PAYROLL_ACCESS': 'Payroll Management',
      'POINTAGE_ACCESS': 'Time Tracking',
      'ABSENCES_ACCESS': 'Absence Management',
      'LEAVE_ACCESS': 'Leave Management', 
      'EMPLOYEE_PROFILES_ACCESS': 'Employee Profiles',
      'AUDIT_ACCESS': 'Audit Logs',
      'SETTINGS_ACCESS': 'System Settings'
    };
    
    return labels[action] || action.replace(/_ACCESS$/, '').replace(/_/g, ' ')
      .toLowerCase().replace(/\b\w/g, l => l.toUpperCase());
  }

  get UsersWithAdditionalPermissions(): number {
    return this.userPermissionSummaries.filter(u => u.additionalAccessPermissions > 0).length;
  }

  bulkRemoveAdditionalPermissions(userIds: number[]) {
    if (confirm('Remove all additional permissions from selected users?')) {
      userIds.forEach(userId => {
        this.adminService.updateUserPermissions(userId, { additionalPermissionIds: [] })
          .subscribe({
            next: () => this.loadUserPermissionSummaries(),
            error: (err) => console.error('Error removing permissions:', err)
          });
      });
    }
  }
}