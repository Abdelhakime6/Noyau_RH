import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { DepartmentService, Department } from '../../../core/service/department-service';
import { Position, PositionService } from '../../../core/service/position-service';

@Component({
  selector: 'app-department-position',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './department-position.html',
  styleUrls: ['./department-position.css']
})
export class DepartmentPositionComponent implements OnInit {
  departments: Department[] = [];
  positions: Position[] = [];
  selectedDepartment: Department | null = null;
  selectedPosition: Position | null = null;
  
  departmentForm: FormGroup;
  positionForm: FormGroup;
  
  showDepartmentModal = false;
  showPositionModal = false;
  isDepartmentEditing = false;
  isPositionEditing = false;
  isLoading = false;
  
  errorMessage = '';
  successMessage = '';

  constructor(
    private fb: FormBuilder,
    private departmentService: DepartmentService,
    private positionService: PositionService
  ) {
    this.departmentForm = this.fb.group({
      nom: ['', [Validators.required, Validators.minLength(2)]]
    });
    
    this.positionForm = this.fb.group({
      titre: ['', [Validators.required, Validators.minLength(2)]],
      departmentId: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.loadDepartments();
    this.loadPositions();
  }

  // Enhanced data loading with better error handling
  loadDepartments(): void {
    console.log('Loading departments...');
    this.departmentService.getAllDepartments().subscribe({
      next: (departments) => {
        console.log('Departments loaded:', departments);
        this.departments = departments;
      },
      error: (error) => {
        this.errorMessage = 'Failed to load departments.';
        console.error('Error loading departments:', error);
      }
    });
  }

  loadPositions(): void {
    console.log('Loading positions...');
    this.positionService.getAllPositions().subscribe({
      next: (positions) => {
        console.log('Positions loaded:', positions);
        console.log('Positions structure:', JSON.stringify(positions, null, 2));
        this.positions = positions;
      },
      error: (error) => {
        this.errorMessage = 'Failed to load positions.';
        console.error('Error loading positions:', error);
        console.error('Full error object:', error);
      }
    });
  }

  getPositionsForDepartment(departmentId: number): Position[] {
    console.log(`Getting positions for department ${departmentId}`);
    console.log('All positions:', this.positions);
    
    const filtered = this.positions.filter(pos => {
      console.log(`Position ${pos.id}: department =`, pos.department);
      return pos.department?.id === departmentId;
    });
    
    console.log(`Filtered positions for department ${departmentId}:`, filtered);
    return filtered;
  }

  // Enhanced position creation with better data refresh
  onPositionSubmit(): void {
    if (this.positionForm.valid) {
      const formValue = this.positionForm.value;
      console.log('Submitting position form:', formValue);

      if (this.isPositionEditing && this.selectedPosition) {
        // Update existing position
        const positionData: Position = {
          titre: formValue.titre.trim(),
          department: { id: formValue.departmentId, nom: '' }
        };

        console.log('Updating position:', positionData);
        this.positionService.updatePosition(this.selectedPosition.id!, positionData).subscribe({
          next: (updatedPosition) => {
            console.log('Position updated successfully:', updatedPosition);
            this.successMessage = 'Position updated successfully!';
            this.loadPositions(); 
            this.loadDepartments(); 
            this.closePositionModal();
          },
          error: (error) => {
            console.error('Error updating position:', error);
            this.errorMessage = 'Failed to update position.';
          }
        });
      } else {
        console.log('Creating new position:', formValue.titre, 'in department:', formValue.departmentId);
        this.positionService.createPositionInDepartment(formValue.titre.trim(), formValue.departmentId).subscribe({
          next: (createdPosition) => {
            console.log('Position created successfully:', createdPosition);
            this.successMessage = 'Position created successfully!';
            this.loadPositions(); 
            this.loadDepartments(); 
            this.closePositionModal();
          },
          error: (error) => {
            console.error('Error creating position:', error);
            console.error('Full error details:', error);
            this.errorMessage = 'Failed to create position.';
          }
        });
      }
    } else {
      console.log('Position form is invalid:', this.positionForm.errors);
    }
  }

  deletePosition(position: Position): void {
  console.log('=== DELETE POSITION DEBUG START ===');
  console.log('Position to delete:', position);
  console.log('Position ID:', position.id);
  console.log('Position ID type:', typeof position.id);
  
  // Validate position has ID
  if (!position.id) {
    console.error('ERROR: Position has no ID');
    this.errorMessage = 'Cannot delete position: No ID found';
    return;
  }

  const confirmMessage = `Are you sure you want to delete position "${position.titre}"?`;
  
  if (confirm(confirmMessage)) {
    console.log('User confirmed deletion');
    console.log('Calling deletePosition service with ID:', position.id);
    
    // Set loading state
    this.isLoading = true;
    
    this.positionService.deletePosition(position.id).subscribe({
      next: (response) => {
        console.log('Delete successful - Response:', response);
        console.log('Response type:', typeof response);
        this.successMessage = `Position "${position.titre}" deleted successfully.`;
        this.isLoading = false;
        
        // Force refresh data
        console.log('Refreshing data after successful delete...');
        this.loadPositions(); 
        this.loadDepartments(); 
      },
      error: (error) => {
        console.log('=== DELETE ERROR DETAILS ===');
        console.error('Full error object:', error);
        console.error('Error status:', error.status);
        console.error('Error statusText:', error.statusText);
        console.error('Error message:', error.message);
        console.error('Error body:', error.error);
        console.error('Error URL:', error.url);
        
        this.isLoading = false;
        
        // Provide specific error messages based on status code
        if (error.status === 400) {
          this.errorMessage = 'Cannot delete position: It may be assigned to employees.';
        } else if (error.status === 404) {
          this.errorMessage = 'Position not found. It may have already been deleted.';
        } else if (error.status === 500) {
          this.errorMessage = 'Server error occurred while deleting position.';
        } else if (error.status === 0) {
          this.errorMessage = 'Network error: Cannot connect to server.';
        } else {
          this.errorMessage = `Failed to delete position (Error ${error.status})`;
        }
      },
      complete: () => {
        console.log('Delete operation completed');
        console.log('=== DELETE POSITION DEBUG END ===');
      }
    });
  } else {
    console.log('User cancelled deletion');
  }
}

  openDepartmentModal(department: Department | null = null): void {
    this.selectedDepartment = department;
    this.isDepartmentEditing = !!department;
    this.showDepartmentModal = true;
    
    if (department) {
      this.departmentForm.patchValue({ nom: department.nom });
    } else {
      this.departmentForm.reset();
    }
    this.clearMessages();
  }

  closeDepartmentModal(): void {
    this.showDepartmentModal = false;
    this.selectedDepartment = null;
    this.isDepartmentEditing = false;
    this.departmentForm.reset();
    this.clearMessages();
  }

  onDepartmentSubmit(): void {
    if (this.departmentForm.valid) {
      const departmentData: Department = {
        nom: this.departmentForm.value.nom.trim()
      };

      if (this.isDepartmentEditing && this.selectedDepartment) {
        this.departmentService.updateDepartment(this.selectedDepartment.id!, departmentData).subscribe({
          next: () => {
            this.successMessage = 'Department updated successfully!';
            this.loadDepartments();
            this.closeDepartmentModal();
          },
          error: (error) => {
            this.errorMessage = 'Failed to update department.';
            console.error('Error updating department:', error);
          }
        });
      } else {
        this.departmentService.createDepartment(departmentData).subscribe({
          next: () => {
            this.successMessage = 'Department created successfully!';
            this.loadDepartments();
            this.closeDepartmentModal();
          },
          error: (error) => {
            this.errorMessage = 'Failed to create department.';
            console.error('Error creating department:', error);
          }
        });
      }
    }
  }

  deleteDepartment(department: Department): void {
    const confirmMessage = `Are you sure you want to delete "${department.nom}"? This will also delete all positions in this department.`;
    
    if (confirm(confirmMessage)) {
      this.departmentService.deleteDepartment(department.id!).subscribe({
        next: () => {
          this.successMessage = `Department "${department.nom}" deleted successfully.`;
          this.loadDepartments();
          this.loadPositions(); // Refresh positions as they might be affected
        },
        error: (error) => {
          this.errorMessage = 'Failed to delete department.';
          console.error('Error deleting department:', error);
        }
      });
    }
  }

  // Position Management
  openPositionModal(position: Position | null = null, departmentId?: number): void {
    this.selectedPosition = position;
    this.isPositionEditing = !!position;
    this.showPositionModal = true;
    
    if (position) {
      this.positionForm.patchValue({
        titre: position.titre,
        departmentId: position.department?.id
      });
    } else {
      this.positionForm.reset();
      if (departmentId) {
        this.positionForm.patchValue({ departmentId });
      }
    }
    this.clearMessages();
  }

  closePositionModal(): void {
    this.showPositionModal = false;
    this.selectedPosition = null;
    this.isPositionEditing = false;
    this.positionForm.reset();
    this.clearMessages();
  }

 

  // Utility Methods
  private clearMessages(): void {
    this.errorMessage = '';
    this.successMessage = '';
    setTimeout(() => {
      this.errorMessage = '';
      this.successMessage = '';
    }, 3000);
  }

  isFieldInvalid(formGroup: FormGroup, fieldName: string): boolean {
    const field = formGroup.get(fieldName);
    return !!(field && field.invalid && (field.dirty || field.touched));
  }

  getDepartmentName(departmentId: number): string {
    const dept = this.departments.find(d => d.id === departmentId);
    return dept?.nom || 'Unknown Department';
  }

  refreshData(): void {
    console.log('Manual refresh triggered');
    this.loadDepartments();
    this.loadPositions();
  }

  // Add debugging method to check data state
  debugPositions(): void {
    console.log('=== DEBUG INFO ===');
    console.log('Departments:', this.departments);
    console.log('Positions:', this.positions);
    this.departments.forEach(dept => {
      const positions = this.getPositionsForDepartment(dept.id!);
      console.log(`Department "${dept.nom}" (${dept.id}) has ${positions.length} positions:`, positions);
    });
  }
}