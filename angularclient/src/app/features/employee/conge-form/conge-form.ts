import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { CongeService, CreateCongeRequest } from '../../../core/service/conges-service';
import { AuthService } from '../../../core/service/auth-service';

@Component({
  selector: 'app-conge-form',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './conge-form.html',
  styleUrls: ['./conge-form.css']
})
export class CongeFormComponent implements OnInit {
  congeForm: FormGroup;
  congeTypes: string[] = [];
  isLoading = false;
  isSubmitting = false;
  minDate = new Date().toISOString().split('T')[0];
  submitError = '';

  constructor(
    private fb: FormBuilder,
    private congeService: CongeService,
    private authService: AuthService,
    private router: Router
  ) {
    this.congeForm = this.fb.group({
      typeConge: ['', Validators.required],
      dateDebut: ['', Validators.required],
      dateFin: ['', Validators.required],
      motif: ['', [Validators.required, Validators.minLength(10)]]
    });
  }

  ngOnInit() {
    this.loadCongeTypes();
    this.setupDateValidation();
  }

  loadCongeTypes() {
    this.isLoading = true;
    const fallbackTypes = ['Congé payé', 'RTT', 'Congé maladie', 'Sans solde'];
    this.congeService.getCongeTypes().subscribe({
      next: (types) => {
        this.congeTypes = (types && types.length > 0) ? types : fallbackTypes;
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Erreur lors du chargement des types de congés:', err);
        this.congeTypes = fallbackTypes;
        this.isLoading = false;
      }
    });
  }

  setupDateValidation() {
    this.congeForm.get('dateDebut')?.valueChanges.subscribe(dateDebut => {
      if (dateDebut) {
        this.congeForm.get('dateFin')?.setValidators([
          Validators.required,
          this.dateFinValidator.bind(this)
        ]);
        this.congeForm.get('dateFin')?.updateValueAndValidity();
      }
    });
  }

  dateFinValidator(control: any) {
    const dateDebut = this.congeForm.get('dateDebut')?.value;
    const dateFin = control.value;
    
    if (dateDebut && dateFin) {
      const debut = new Date(dateDebut);
      const fin = new Date(dateFin);
      
      if (fin < debut) return { dateFinInvalid: true };
      const diffDays = this.congeService.calculateCongeDays(debut, fin);
      if (diffDays > 30) return { dateFinTooLong: true };
    }
    
    return null;
  }

  onSubmit() {
    if (this.congeForm.invalid) {
      this.congeForm.markAllAsTouched();
      return;
    }

    this.isSubmitting = true;
    this.submitError = '';

    const formValue = this.congeForm.value;
    const currentUser = this.authService.getCurrentUser();

    if (!currentUser) {
      this.submitError = "Impossible de récupérer l'utilisateur courant.";
      this.isSubmitting = false;
      return;
    }

    const congeRequest: CreateCongeRequest = {
      employeId: currentUser.id,
      typeConge: formValue.typeConge,
      dateDebut: formValue.dateDebut,
      dateFin: formValue.dateFin,
      motif: formValue.motif,
    };

    this.congeService.createConge(congeRequest).subscribe({
      next: () => this.router.navigate(['/app-employe-main/app-conge-list']),
      error: (err) => {
        console.error('Erreur lors de la création de la demande:', err);
        this.submitError = err?.error?.message || 'Impossible de soumettre la demande.';
        this.isSubmitting = false;
      }
    });
  }

  onCancel() {
   this.router.navigate(['/app-employe-main/app-conge-list']);
  }

  calculateDays() {
    const dateDebut = this.congeForm.get('dateDebut')?.value;
    const dateFin = this.congeForm.get('dateFin')?.value;
    if (dateDebut && dateFin) {
      return this.congeService.calculateCongeDays(new Date(dateDebut), new Date(dateFin));
    }
    return 0;
  }

  getFieldError(fieldName: string): string {
    const field = this.congeForm.get(fieldName);
    if (field?.invalid && field?.touched) {
      if (field.errors?.['required']) return 'Ce champ est requis';
      if (field.errors?.['minlength']) return `Minimum ${field.errors['minlength'].requiredLength} caractères`;
      if (field.errors?.['dateFinInvalid']) return 'La date de fin doit être après la date de début';
      if (field.errors?.['dateFinTooLong']) return 'La période de congé ne peut pas dépasser 30 jours';
    }
    return '';
  }

  isFieldInvalid(fieldName: string): boolean {
    const field = this.congeForm.get(fieldName);
    return field ? field.invalid && field.touched : false;
  }
}