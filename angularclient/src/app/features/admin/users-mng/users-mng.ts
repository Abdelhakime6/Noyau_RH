import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { User } from '../../../models/models';
import { AdminService, CreateUserRequest, UpdateUserRequest } from '../../../core/service/admin-service';
import { CommonModule } from '@angular/common';
import { HttpClientModule } from '@angular/common/http';
import { NgIf } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { TranslatePipe } from '../../../core/pipes/translate.pipe';
@Component({
  selector: 'app-users-mng',
  standalone:true,
  imports: [CommonModule, HttpClientModule,TranslatePipe, FormsModule, ReactiveFormsModule, NgIf],
  templateUrl: './users-mng.html',
  styleUrl: './users-mng.css'
})
export class UsersMng {
  users: User[] = [];
  error: string | null = null;
  isLoading = false;
  successMessage: string | null = null;
  showModal = false;
  showPasswordModal = false;
  isEditMode = false;
  isSubmitting = false;
  currentEditUser: User | null = null;
  passwordResetMessage = '';
  userForm: FormGroup;
  showImportModal = false;
  selectedFile: File | null = null;
  supportedFileTypes: string[] = [];
  importError: string | null = null;
  isImporting = false;
 

  constructor(
    private adminService: AdminService,
    private router: Router,
    private fb: FormBuilder
  ) {
    this.userForm = this.fb.group({
      nom: ['', Validators.required],
      prenom: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      userTypeId: ['', Validators.required],
      isActive: [true]
    });
  }

  ngOnInit() {
    this.loadUsers();
  }

  loadUsers() {
    this.isLoading = true;
    this.error = null;
   
    this.adminService.getAllUsers().subscribe({
      next: (data: User[]) => {
        this.users = data.map(user => ({
          ...user,
          createdAt: user.createdAt ? new Date(user.createdAt) : undefined,
          updatedAt: user.updatedAt ? new Date(user.updatedAt) : undefined
        }));
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Error loading users:', err);
        this.error = this.getErrorMessage(err);
        this.isLoading = false;
      }
    });
  }

  openCreateUserModal() {
    this.isEditMode = false;
    this.currentEditUser = null;
    this.userForm.reset({
      nom: '',
      prenom: '',
      email: '',
      userTypeId: '',
      isActive: true
    });
    this.showModal = true;
  }

  openEditUserModal(user: User) {
    this.isEditMode = true;
    this.currentEditUser = user;
    this.userForm.patchValue({
      nom: user.nom,
      prenom: user.prenom,
      email: user.email,
      userTypeId: user.userTypeId,
      isActive: user.isActive
    });
    this.showModal = true;
  }

  closeModal() {
    this.showModal = false;
    this.isEditMode = false;
    this.currentEditUser = null;
    this.userForm.reset();
  }

  closePasswordModal() {
    this.showPasswordModal = false;
    this.passwordResetMessage = '';
  }

  onSubmit() {
    if (this.userForm.invalid) {
      this.userForm.markAllAsTouched();
      return;
    }

    this.isSubmitting = true;
    this.error = null;

    const formValue = this.userForm.value;
    const userRequest = {
      nom: formValue.nom,
      prenom: formValue.prenom,
      email: formValue.email,
      userTypeId: Number(formValue.userTypeId),
      isActive: formValue.isActive
    };

    if (this.isEditMode && this.currentEditUser) {
      // Update existing user
      this.adminService.updateUser(this.currentEditUser.id, userRequest as UpdateUserRequest).subscribe({
        next: (updatedUser) => {
          this.showSuccess(`User "${updatedUser.prenom} ${updatedUser.nom}" updated successfully`);
          this.closeModal();
          this.loadUsers();
        },
        error: (err) => {
          console.error('Error updating user:', err);
          this.error = this.getErrorMessage(err);
          this.isSubmitting = false;
        }
      });
    } else {
      // Create new user
      this.adminService.createUser(userRequest as CreateUserRequest).subscribe({
        next: (newUser) => {
          this.showSuccess(`User "${newUser.prenom} ${newUser.nom}" created successfully`);
          this.closeModal();
          this.loadUsers();
        },
        error: (err) => {
          console.error('Error creating user:', err);
          this.error = this.getErrorMessage(err);
          this.isSubmitting = false;
        }
      });
    }
  }

  toggleUserStatus(user: User) {
    const action = user.isActive ? 'deactivate' : 'activate';
    if (confirm(`Are you sure you want to ${action} user "${user.prenom} ${user.nom}"?`)) {
      this.isLoading = true;
      this.error = null;

      this.adminService.toggleUserStatus(user.id).subscribe({
        next: (updatedUser) => {
          const status = updatedUser.isActive ? 'activated' : 'deactivated';
          this.showSuccess(`User "${updatedUser.prenom} ${updatedUser.nom}" ${status} successfully`);
          this.loadUsers();
        },
        error: (err) => {
          console.error('Error toggling user status:', err);
          this.error = this.getErrorMessage(err);
          this.isLoading = false;
        }
      });
    }
  }

  resetUserPassword(userId: number) {
    const user = this.users.find(u => u.id === userId);
    if (confirm(`Are you sure you want to reset the password for user "${user?.prenom} ${user?.nom}"?`)) {
      this.isLoading = true;
      this.error = null;

      this.adminService.resetUserPassword(userId).subscribe({
        next: (response) => {
          this.passwordResetMessage = response.message;
          this.showPasswordModal = true;
          this.isLoading = false;
        },
        error: (err) => {
          console.error('Error resetting password:', err);
          this.error = this.getErrorMessage(err);
          this.isLoading = false;
        }
      });
    }
  }

  deleteUser(id: number) {
    const user = this.users.find(u => u.id === id);
    if (confirm(`Are you sure you want to delete user "${user?.prenom} ${user?.nom}"? This action cannot be undone.`)) {
      this.isLoading = true;
      this.error = null;
     
      this.adminService.deleteUser(id).subscribe({
        next: () => {
          this.showSuccess(`User "${user?.prenom} ${user?.nom}" deleted successfully`);
          this.loadUsers();
        },
        error: (err) => {
          console.error('Error deleting user:', err);
          this.error = this.getErrorMessage(err);
          this.isLoading = false;
        }
      });
    }
  }

  private showSuccess(message: string): void {
    this.successMessage = message;
    setTimeout(() => this.successMessage = null, 5000);
    this.isSubmitting = false;
  }

  private getErrorMessage(err: any): string {
    if (err.status === 403) {
      return 'You do not have permission to perform this action.';
    }
    if (err.status === 404) {
      return 'User not found.';
    }
    if (err.status === 409) {
      return 'A user with this email already exists.';
    }
    if (err.status === 400) {
      return err.error?.message || 'Invalid data provided.';
    }
    return err.error?.message || 'An unexpected error occurred.';
  }



  openImportModal() {
  this.showImportModal = true;
  this.selectedFile = null;
  this.importError = null;
  this.loadSupportedFileTypes();
}

closeImportModal() {
  this.showImportModal = false;
  this.selectedFile = null;
  this.importError = null;
  this.isImporting = false; 
}
onFileSelected(event: any) {
  const file = event.target.files[0];
  if (file) {
    this.selectedFile = file;
    this.importError = null;
  }
}

loadSupportedFileTypes() {
  this.adminService.getSupportedImportTypes().subscribe({
    next: (types) => {
      this.supportedFileTypes = types;
    },
    error: (err) => {
      console.error('Error loading supported file types:', err);
    }
  });
}

importUsers() {
  if (!this.selectedFile) {
    this.importError = 'Please select a file to import';
    return;
  }

  this.isImporting = true;
  this.importError = null;

  this.adminService.importUsers(this.selectedFile).subscribe({
    next: (response) => {
      this.isImporting = false; 
      this.showSuccess(`Successfully imported ${response.importedCount} users`);
      this.closeImportModal();
      this.loadUsers();
    },
    error: (err) => {
      console.error('Error importing users:', err);
      this.importError = this.getErrorMessage(err);
      this.isImporting = false;
    }
  });
}

isFileTypeSupported(fileName: string): boolean {
  if (!fileName || this.supportedFileTypes.length === 0) return false;
  return this.supportedFileTypes.some(type => 
    fileName.toLowerCase().endsWith(type.toLowerCase())
  );
}



}