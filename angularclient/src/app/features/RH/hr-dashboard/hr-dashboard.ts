import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/service/auth-service';
import { CongeService, Conge, CongeStats } from '../../../core/service/conges-service';
import { EmployeeProfileService, EmployeeProfile, EmployeeStatus } from '../../../core/service/employee-profile-service';

@Component({
  selector: 'app-hr-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './hr-dashboard.html',
  styleUrls: ['./hr-dashboard.css']
})
export class HRDashboard implements OnInit {
  currentUser: any = null;
  congeStats: CongeStats | null = null;
  employeeStats: any = null;
  pendingConges: Conge[] = [];
  recentConges: Conge[] = [];
  isLoading = false;
  selectedConge: Conge | null = null;
  showApproveModal = false;
  approveComment = '';
  approveStatus: 'APPROUVE' | 'REJETE' = 'APPROUVE';

  constructor(
    private authService: AuthService,
    private congeService: CongeService,
    private employeeProfileService: EmployeeProfileService,
    private router: Router
  ) {
    this.currentUser = this.authService.getCurrentUser();
  }

  ngOnInit() {
    this.loadDashboardData();
  }

  loadDashboardData() {
    this.isLoading = true;
    
    this.congeService.getCongeStats().subscribe({
      next: (stats) => {
        this.congeStats = stats;
      },
      error: (err) => {
        console.error('Erreur lors du chargement des statistiques de congés:', err);
      }
    });

    this.employeeProfileService.getAllProfiles().subscribe({
      next: (profiles: EmployeeProfile[]) => {
        this.employeeStats = this.calculateEmployeeStats(profiles);
      },
      error: (err) => {
        console.error('Erreur lors du chargement des profils employés:', err);
        this.employeeStats = {
          totalEmployees: 0,
          activeEmployees: 0,
          employeesByDepartment: {}
        };
      }
    });

    // Charger les congés en attente
    this.loadPendingConges();

    // Charger les congés récents
    this.loadRecentConges();
    
    this.isLoading = false;
  }

  // Helper method to calculate employee statistics
  private calculateEmployeeStats(profiles: EmployeeProfile[]): any {
    const totalEmployees = profiles.length;
    
    const activeEmployees = profiles.filter(profile => 
      profile.status === EmployeeStatus.ACTIF || profile.status === EmployeeStatus.EN_CONGÉ
    ).length;

    // Calculate employees by department
    const employeesByDepartment: { [key: string]: number } = {};
    profiles.forEach(profile => {
      const dept = profile.department || 'Non spécifié';
      employeesByDepartment[dept] = (employeesByDepartment[dept] || 0) + 1;
    });

    return {
      totalEmployees,
      activeEmployees,
      employeesByDepartment
    };
  }

  loadPendingConges() {
    this.congeService.getPendingConges().subscribe({
      next: (conges) => {
        this.pendingConges = conges;
      },
      error: (err) => {
        console.error('Erreur lors du chargement des congés en attente:', err);
      }
    });
  }

  loadRecentConges() {
    this.congeService.getAllConges().subscribe({
      next: (conges) => {
        this.recentConges = conges.slice(0, 5); // Prendre les 5 plus récents
      },
      error: (err) => {
        console.error('Erreur lors du chargement des congés récents:', err);
      }
    });
  }

  openApproveModal(conge: Conge) {
    this.selectedConge = conge;
    this.approveComment = '';
    this.approveStatus = 'APPROUVE';
    this.showApproveModal = true;
  }

  closeApproveModal() {
    this.showApproveModal = false;
    this.selectedConge = null;
    this.approveComment = '';
  }

  approveConge() {
    if (!this.selectedConge) return;
  
    this.isLoading = true;
  
    this.congeService.approveConge(this.selectedConge.id).subscribe({
      next: () => {
        console.log(`Demande de congé approuvée avec succès`);
        this.closeApproveModal();
        this.loadDashboardData();
      },
      error: () => {
        console.error('Erreur lors de la validation de la demande');
        this.isLoading = false;
      }
    });
  }
  
  rejectConge() {
    if (!this.selectedConge) return;
  
    this.isLoading = true;
  
    this.congeService.rejectConge(this.selectedConge.id).subscribe({
      next: () => {
        console.log(`Demande de congé rejetée avec succès`);
        this.closeApproveModal();
        this.loadDashboardData();
      },
      error: () => {
        console.error('Erreur lors du rejet de la demande');
        this.isLoading = false;
      }
    });
  }
  

  navigateToConges() {
    this.router.navigate(['/hr/conges']);
  }

  navigateToUsers() {
    this.router.navigate(['/admin/users']);
  }

  navigateToReports() {
    this.router.navigate(['/hr/reports']);
  }

  getStatusBadgeClass(status: string): string {
    switch (status) {
      case 'EN_ATTENTE':
        return 'badge-warning';
      case 'APPROUVE':
        return 'badge-success';
      case 'REJETE':
        return 'badge-danger';
      default:
        return 'badge-secondary';
    }
  }

  getStatusText(status: string): string {
    switch (status) {
      case 'EN_ATTENTE':
        return 'En attente';
      case 'APPROUVE':
        return 'Approuvé';
      case 'REJETE':
        return 'Rejeté';
      default:
        return status;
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
    const debut = this.formatDate(dateDebut);
    const fin = this.formatDate(dateFin);
    return `${debut} - ${fin}`;
  }

  calculateCongeDays(dateDebut: Date, dateFin: Date): number {
    const start = new Date(dateDebut);
    const end = new Date(dateFin);
    const diffTime = Math.abs(end.getTime() - start.getTime());
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    return diffDays + 1;
  }

  getUserFullName(conge: Conge): string {
    if (conge.employe) {
      return `${conge.employe.prenom} ${conge.employe.nom}`;
    }
    return 'Utilisateur inconnu';
  }

  getUrgencyClass(conge: Conge): string {
    const startDate = new Date(conge.dateDebut);
    const today = new Date();
    const daysUntilStart = Math.ceil((startDate.getTime() - today.getTime()) / (1000 * 60 * 60 * 24));
    
    if (daysUntilStart <= 3) return 'urgent';
    if (daysUntilStart <= 7) return 'moderate';
    return 'normal';
  }
}