import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/service/auth-service';
import { TimeTrackingService } from '../../../core/service/timeentry-service';
import { CongeService, CongeStats } from '../../../core/service/conges-service';
import { EmployeeProfileService, EmployeeProfile } from '../../../core/service/employee-profile-service';

@Component({
  selector: 'app-employee-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './employee-dashboard.html',
  styleUrls: ['./employee-dashboard.css']
})
export class EmployeeDashboard implements OnInit {
  currentUser: any = null;
  userProfile: EmployeeProfile | null = null;
  congeStats: CongeStats | null = null;
  isLoading = false;
  isCheckingIn = false;
  isCheckingOut = false;
  lastAction = '';
  timeHistory: string[] = [];
  currentTime = new Date();
  timeInterval: any;

  constructor(
    private authService: AuthService,
    private timeService: TimeTrackingService,
    private congeService: CongeService,
    private employeeProfileService: EmployeeProfileService,
    private router: Router
  ) {
    this.currentUser = this.authService.getCurrentUser();
  }

  ngOnInit() {
    this.loadDashboardData();
    this.startTimeUpdate();
  }

  ngOnDestroy() {
    if (this.timeInterval) {
      clearInterval(this.timeInterval);
    }
  }

  loadDashboardData() {
    this.isLoading = true;
    
    // Charger le profil utilisateur avec EmployeeProfileService
    if (this.currentUser?.email) {
      this.employeeProfileService.getProfile(this.currentUser.email).subscribe({
        next: (profile) => {
          this.userProfile = profile;
        },
        error: (err) => {
          console.error('Erreur lors du chargement du profil:', err);
        }
      });
    }

    // Charger les statistiques de congés
    this.congeService.getCongeStats().subscribe({
      next: (stats) => {
        this.congeStats = stats;
      },
      error: (err) => {
        console.error('Erreur lors du chargement des statistiques de congés:', err);
      }
    });

    // Charger l'historique de pointage
    this.loadTimeHistory();
    
    this.isLoading = false;
  }

  startTimeUpdate() {
    this.timeInterval = setInterval(() => {
      this.currentTime = new Date();
    }, 1000);
  }

  loadTimeHistory() {
    this.timeService.getHistory().subscribe({
      next: (history) => {
        this.timeHistory = history || [];
      },
      error: (err) => {
        console.error('Erreur lors du chargement de l\'historique:', err);
      }
    });
  }

  onCheckIn() {
    this.isCheckingIn = true;
    this.timeService.checkIn().subscribe({
      next: (message) => {
        this.lastAction = message || 'Pointage d\'entrée effectué';
        console.log(this.lastAction);
        this.loadTimeHistory();
        this.isCheckingIn = false;
      },
      error: (err) => {
        console.error('Erreur lors du pointage d\'entrée');
        this.isCheckingIn = false;
      }
    });
  }

  onCheckOut() {
    this.isCheckingOut = true;
    this.timeService.checkOut().subscribe({
      next: (message) => {
        this.lastAction = message || 'Pointage de sortie effectué';
        console.log(this.lastAction);
        this.loadTimeHistory();
        this.isCheckingOut = false;
      },
      error: (err) => {
        console.error('Erreur lors du pointage de sortie');
        this.isCheckingOut = false;
      }
    });
  }

  navigateToAbs() {
    this.router.navigate(['/app-employe-main/app-absence']);
  }

  navigateToConges() {
    this.router.navigate(['/app-employe-main/app-conge-form']);
  }

  navigateToProfile() {
    this.router.navigate(['/profile']);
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

  formatDate(date: Date | string): string {
    if (!date) return '';
    return new Date(date).toLocaleDateString('fr-FR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric'
    });
  }

  formatTime(date: Date): string {
    return new Date(date).toLocaleTimeString('fr-FR', {
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  trackByIndex(index: number): number {
    return index;
  }
}