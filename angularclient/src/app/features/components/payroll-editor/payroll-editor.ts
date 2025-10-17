import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PayrollResponse } from '../../../core/service/payroll-service';
import { AuthService } from '../../../core/service/auth-service';
import { EmployeeProfile } from '../../../core/service/employee-profile-service';
import jsPDF from 'jspdf';
import html2canvas from 'html2canvas';

export interface CompanyInfo {
  name: string;
  address: string;
  city: string;
  phone: string;
  email: string;
  logo?: string;
}

export interface PayslipTemplate {
  id: string;
  name: string;
  showLogo: boolean;
  showCompanyInfo: boolean;
  showEmployeePhoto: boolean;
  headerColor: string;
  accentColor: string;
  fontSize: number;
  fontFamily: string;
  includeSignature: boolean;
  customFooter: string;
}

@Component({
  selector: 'app-payslip-editor',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl:'./payroll-editor.html',
  styleUrls: ['./payroll-editor.css']
})
export class PayslipEditorComponent implements OnInit {
  @Input() payroll!: PayrollResponse;
  @Input() isVisible: boolean = false;

  isHR: boolean = false;

  isGenerating: boolean = false;
  selectedTemplateId: string = 'default';

   selectedLogoFile: File | null = null;
  logoPreviewUrl: string | null = null;

  companyInfo: CompanyInfo = {
    name: 'Votre Entreprise',
    address: '123 Rue Example',
    city: 'Casablanca, Maroc',
    phone: '+212 5XX-XXXXXX',
    email: 'contact@entreprise.ma'
  };

  templates: PayslipTemplate[] = [
    {
      id: 'default',
      name: 'Modèle Standard',
      showLogo: true,
      showCompanyInfo: true,
      showEmployeePhoto: false,
      headerColor: '#0d6efd',
      accentColor: '#6f42c1',
      fontSize: 12,
      fontFamily: 'Arial, sans-serif',
      includeSignature: true,
      customFooter: 'Ce document est généré automatiquement et ne nécessite pas de signature.'
    },
    {
      id: 'modern',
      name: 'Modèle Moderne',
      showLogo: true,
      showCompanyInfo: true,
      showEmployeePhoto: false,
      headerColor: '#198754',
      accentColor: '#20c997',
      fontSize: 13,
      fontFamily: 'Helvetica, sans-serif',
      includeSignature: false,
      customFooter: 'Document confidentiel - Usage interne uniquement'
    },
    {
      id: 'minimal',
      name: 'Modèle Minimal',
      showLogo: false,
      showCompanyInfo: true,
      showEmployeePhoto: false,
      headerColor: '#6c757d',
      accentColor: '#495057',
      fontSize: 11,
      fontFamily: 'Times New Roman, serif',
      includeSignature: true,
      customFooter: ''
    }
  ];

  currentTemplate: PayslipTemplate = { ...this.templates[0] };
  constructor(
    private authService:AuthService
  ){}

  ngOnInit(): void {
    this.checkHRStatus();
    this.onTemplateChange();
  }

  onTemplateChange(): void {
    const template = this.templates.find(t => t.id === this.selectedTemplateId);
    if (template) {
      this.currentTemplate = { ...template };
    }
  }

  onLogoFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file && file.type.startsWith('image/')) {
      this.selectedLogoFile = file;
      
      // Create preview URL
      const reader = new FileReader();
      reader.onload = (e) => {
        this.logoPreviewUrl = e.target?.result as string;
        // Update company info with the new logo
        this.companyInfo.logo = this.logoPreviewUrl;
      };
      reader.readAsDataURL(file);
    } else {
      alert('Veuillez sélectionner un fichier image valide (PNG, JPG, etc.)');
    }
  }

   removeLogo(): void {
    this.selectedLogoFile = null;
    this.logoPreviewUrl = null;
    this.companyInfo.logo = undefined;
    
    // Reset file input
    const fileInput = document.getElementById('logoInput') as HTMLInputElement;
    if (fileInput) {
      fileInput.value = '';
    }
  }

  resetToDefault(): void {
    this.selectedTemplateId = 'default';
    this.onTemplateChange();
    this.removeLogo();
  }

  close(): void {
    this.isVisible = false;
  }

  async generatePDF(): Promise<void> {
    this.isGenerating = true;
    
    try {
      const element = document.getElementById('payslip-preview');
      if (!element) {
        throw new Error('Preview element not found');
      }

      // Create canvas from HTML
      const canvas = await html2canvas(element, {
        scale: 2,
        logging: false,
        useCORS: true,
        allowTaint: true,
        backgroundColor: '#ffffff'
      });

      // Create PDF
      const imgWidth = 210; // A4 width in mm
      const pageHeight = 297; // A4 height in mm
      const imgHeight = (canvas.height * imgWidth) / canvas.width;
      let heightLeft = imgHeight;

      const pdf = new jsPDF('p', 'mm', 'a4');
      let position = 0;

      // Add first page
      pdf.addImage(canvas.toDataURL('image/png'), 'PNG', 0, position, imgWidth, imgHeight);
      heightLeft -= pageHeight;

      // Add additional pages if needed
      while (heightLeft >= 0) {
        position = heightLeft - imgHeight;
        pdf.addPage();
        pdf.addImage(canvas.toDataURL('image/png'), 'PNG', 0, position, imgWidth, imgHeight);
        heightLeft -= pageHeight;
      }

      // Generate filename
      const filename = `fiche_paie_${this.payroll.employeeMatricule}_${this.payroll.periodMonth}_${this.payroll.periodYear}.pdf`;
      
      // Download PDF
      pdf.save(filename);

    } catch (error) {
      console.error('Error generating PDF:', error);
      alert('Erreur lors de la génération du PDF');
    } finally {
      this.isGenerating = false;
    }
  }

  formatCurrency(amount: number): string {
    return new Intl.NumberFormat('fr-MA', {
      style: 'currency',
      currency: 'MAD'
    }).format(amount);
  }

  getMonthName(month: number): string {
    const months = [
      'Janvier', 'Février', 'Mars', 'Avril', 'Mai', 'Juin',
      'Juillet', 'Août', 'Septembre', 'Octobre', 'Novembre', 'Décembre'
    ];
    return months[month - 1] || 'Mois Invalide';
  }

  getTotalDeductions(): number {
    return (this.payroll.socialSecurity || 0) +
           (this.payroll.incomeTax || 0) +
           (this.payroll.advanceDeduction || 0) +
           (this.payroll.otherDeductions || 0);
  }

   private checkHRStatus(): void {
    const user = this.authService.getCurrentUser();
    this.isHR = user?.permissions?.includes('HR') || false;
    console.log('HR status check:', this.isHR, 'User permissions:', user?.permissions);
  }

}