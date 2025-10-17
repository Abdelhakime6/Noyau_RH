import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { CongeService, Conge } from '../../../core/service/conges-service';
import { AuthService } from '../../../core/service/auth-service';

@Component({
  selector: 'app-conge-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './conge-list.html',
  styleUrls: ['./conge-list.css']
})
export class CongeListComponent implements OnInit {
  conges: Conge[] = [];
  isLoading = false;
  isHR = false;
  errorMessage = '';

  constructor(
    private congeService: CongeService,
    private authService: AuthService,
    private router: Router
  ) {}

   ngOnInit() {
    this.checkHRStatus();
    this.loadConges();
  }

  private checkHRStatus(): void {
    const user = this.authService.getCurrentUser();
    this.isHR = user?.permissions?.includes('HR') || false;
    console.log('HR status check:', this.isHR, 'User permissions:', user?.permissions);
  }

  loadConges() {
  this.isLoading = true;
  this.errorMessage = '';
  
  const observable = this.isHR
    ? this.congeService.getAllConges()
    : this.congeService.getMyConges();
    
  observable.subscribe({
    next: (conges) => {
      this.conges = conges;
      this.isLoading = false;
    },
    error: (err) => {
      console.error('Erreur lors du chargement des congés:', err);
      
      if (err?.error?.error) {
        this.errorMessage = err.error.error;
      } else if (err?.error?.message) {
        this.errorMessage = err.error.message;
      } else if (typeof err?.error === 'string') {
        this.errorMessage = err.error;
      } else {
        this.errorMessage = 'Impossible de charger les congés. Veuillez réessayer.';
      }
      
      this.isLoading = false;
    }
  });
}

  createNewConge() {
    this.router.navigate(['/app-employe-main/app-conge-form']);

  }

  getStatusBadgeClass(status: string): string {
    switch (status) {
      case 'EN_ATTENTE': return 'badge-warning';
      case 'APPROUVE': return 'badge-success';
      case 'REJETE': return 'badge-danger';
      default: return 'badge-secondary';
    }
  }

  getStatusText(status: string): string {
    switch (status) {
      case 'EN_ATTENTE': return 'En attente';
      case 'APPROUVE': return 'Approuvé';
      case 'REJETE': return 'Rejeté';
      default: return status;
    }
  }

  formatDate(date: Date): string {
    return new Date(date).toLocaleDateString('fr-FR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric'
    });
  }

  formatDateRange(dateDebut: Date, dateFin: Date): string {
    return `${this.formatDate(dateDebut)} - ${this.formatDate(dateFin)}`;
  }

  calculateCongeDays(dateDebut: Date, dateFin: Date): number {
    const start = new Date(dateDebut);
    const end = new Date(dateFin);
    const diffTime = Math.abs(end.getTime() - start.getTime());
    return Math.ceil(diffTime / (1000 * 60 * 60 * 24)) + 1;
  }

  getUserFullName(conge: Conge): string {
    if (conge.employe) {
      return `${conge.employe.prenom} ${conge.employe.nom}`;
    }
    return 'Utilisateur inconnu';
  }

  deleteConge(conge: Conge) {
  if (confirm('Êtes-vous sûr de vouloir supprimer cette demande de congé ?')) {
    this.congeService.deleteConge(conge.id).subscribe({
      next: () => this.loadConges(),
      error: (err) => {
        console.error('Erreur lors de la suppression:', err);
        
        if (err?.error?.error) {
          this.errorMessage = `Erreur lors de la suppression: ${err.error.error}`;
        } else {
          this.errorMessage = 'Erreur lors de la suppression de la demande.';
        }
      }
    });
  }
}

approveConge(conge: Conge) {
  if (confirm('Voulez-vous valider cette demande de congé ?')) {
    this.congeService.approveConge(conge.id).subscribe({
      next: () => this.loadConges(),
      error: (err) => {
        console.error('Erreur validation:', err);
        this.errorMessage = 'Impossible de valider cette demande.';
      }
    });
  }
}

rejectConge(conge: Conge) {
  if (confirm('Voulez-vous rejeter cette demande de congé ?')) {
    this.congeService.rejectConge(conge.id).subscribe({
      next: () => this.loadConges(),
      error: (err) => {
        console.error('Erreur rejet:', err);
        this.errorMessage = 'Impossible de rejeter cette demande.';
      }
    });
  }
}


  retry() {
    this.loadConges();
  }
}