import { NgModule } from '@angular/core';
import { Routes, RouterModule } from '@angular/router';
import { LoginComponent } from './features/auth/login/login';
import { AdminDashboard } from './features/admin/admin-dashboard/admin-dashboard';
import { AdminGuard } from './core/guards/admin-guard';
import { HRGuard } from './core/guards/hr-guard';
import { EmployeeGuard } from './core/guards/employee-guard';
import { ModuleGuard } from './core/guards/module-guard'; // Add this import
import { HRDashboard } from './features/RH/hr-dashboard/hr-dashboard';
import { EmployeeDashboard } from './features/employee/employee-dashboard/employee-dashboard';
import { EmpEmployeeProfile } from './features/employee/emp-employee-profile/emp-employee-profile';
import { AuthGuard } from './core/guards/auth-guard';
import { EmployeMain } from './features/employee/employe-main/employe-main';
import { ChatComponent } from './features/chat/chat';
import { AdminMain } from './features/admin/admin-main/admin-main';
import { RhMain } from './features/RH/rh-main/rh-main';
import { PayrollComponent } from './features/components/payroll/payroll';
import { AbsenceTestComponent } from './features/components/absence/absence';
import { ChatbotComponent } from './features/components/chatbot/chat-bot';
import { UsersMng } from './features/admin/users-mng/users-mng';
import { CongeFormComponent } from './features/employee/conge-form/conge-form';
import { CongeListComponent } from './features/components/conge-list/conge-list';
import { SettingsComponent } from './features/components/settings/settings';
import { DepartmentPositionComponent } from './features/RH/department-position/department-position';
import { ContractManagementComponent } from './features/components/contract/contract';
import { PermissionsManagementComponent } from './features/admin/permission-management/permission-management';
import { HrEmployeeProfileComponent } from './features/RH/hr-employee-profile-component/hr-employee-profile-component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
 
  {
    path: 'app-admin-main',
    component: AdminMain,
    canActivate: [AuthGuard, AdminGuard],
    children: [
      {
        path: '',
        redirectTo: 'admin-dashboard',
        pathMatch: 'full'
      },
      {
        path: 'admin-dashboard',
        component: AdminDashboard,
        canActivate: [AuthGuard, AdminGuard],
        data: { permission: 'ADMIN' }
      },
      {
        path: 'chat',
        component: ChatComponent,
        canActivate: [AuthGuard, ModuleGuard],
        data: { permission: 'CONVERSATIONS_ACCESS' }
      },
      {
        path: 'app-settings',
        component: SettingsComponent,
        canActivate: [AuthGuard, ModuleGuard],
        
      },
      {
        path: 'app-chat-bot',
        component: ChatbotComponent,
        canActivate: [AuthGuard, ModuleGuard],
        data: { permission: 'ACCESS_CHATBOT' }
      },
       {
        path: 'app-permissions-management',
        component: PermissionsManagementComponent,
        canActivate: [AuthGuard, AdminGuard, ModuleGuard],
        data: { permission: 'ADMIN' }
      },
      {
        path: 'app-users-mng',
        component: UsersMng,
        canActivate: [AuthGuard, AdminGuard, ModuleGuard],
        data: { permission: 'ADMIN' }
      }
    ]
  },

  {
    path: 'app-rh-main',
    component: RhMain,
    canActivate: [AuthGuard, HRGuard],
    children: [
      {
        path: '',
        redirectTo: 'hr-dashboard',
        pathMatch: 'full'
      },
      {
        path: 'hr-dashboard',
        component: HRDashboard,
        canActivate: [AuthGuard, HRGuard],
        data: { permission: 'HR' }
      },
      {
        path: 'app-hr-employee-profile',
        component: HrEmployeeProfileComponent,
        canActivate: [AuthGuard, HRGuard, ModuleGuard],
        data: { permission: 'EMPLOYEE_PROFILES_ACCESS' }
      },
       {
        path: 'app-payroll',
        component: PayrollComponent,
        canActivate: [AuthGuard, ModuleGuard],
        data: { permission: 'PAYROLL_ACCESS' }

      }
,
      {
        path: 'app-department-position',
        component: DepartmentPositionComponent,
        canActivate: [AuthGuard, HRGuard, ModuleGuard],
        data: { permission: 'DEPARTMENTS_ACCESS' }
      },//
       {
        path: 'app-conge-list',
        component: CongeListComponent,
        canActivate: [AuthGuard, HRGuard, ModuleGuard],
        data: { permission: 'LEAVE_ACCESS' }
      },
      {
        path: 'app-contract-management',
        component: ContractManagementComponent,
        canActivate: [AuthGuard, HRGuard, ModuleGuard],
        data: { permission: 'CONTRACTS_ACCESS' }
      },
      {
        path: 'chat',
        component: ChatComponent,
        canActivate: [AuthGuard, ModuleGuard],
        data: { permission: 'CONVERSATIONS_ACCESS' }
      },
      {
        path: 'app-chat-bot',
        component: ChatbotComponent,
        canActivate: [AuthGuard, ModuleGuard],
        data: { permission: 'CHATBOT_ACCESS' }
      },
       {
        path: 'app-absence',
        component: AbsenceTestComponent,
        canActivate: [AuthGuard, ModuleGuard],
        data: {permission: 'ABSENCES_ACCESS'}
      },
      {
        path: 'app-settings',
        component: SettingsComponent,
        canActivate: [AuthGuard, ModuleGuard],
        
      }
    ]
  },
 
  {
    path: 'app-employe-main',
    component: EmployeMain,
    canActivate: [AuthGuard, EmployeeGuard],
    children: [
      {
        path: '',
        redirectTo: 'employee-dashboard',
        pathMatch: 'full'
      },
       {
        path: 'app-conge-list',
        component: CongeListComponent,
        canActivate: [AuthGuard, EmployeeGuard, ModuleGuard],
        data: { permission: 'LEAVE_ACCESS' }
      },
      {
        path: 'employee-dashboard',
        component: EmployeeDashboard,
        canActivate: [AuthGuard, EmployeeGuard],
        data: { permission: 'EMPLOYEE' }
      },
       {
        path: 'app-department-position',
        component: DepartmentPositionComponent,
        canActivate: [AuthGuard, EmployeeGuard, ModuleGuard],
        data: { permission: 'DEPARTMENTS_ACCESS' }
      },
      {
        path: 'app-emp-employee-profile',
        component: EmpEmployeeProfile,
        canActivate: [AuthGuard, EmployeeGuard, ModuleGuard],
        data: { permission: 'EMPLOYEE_PROFILES_ACCESS' }
      },
      {
        path: 'app-contract-management',
        component: ContractManagementComponent,
        canActivate: [AuthGuard, EmployeeGuard, ModuleGuard],
        data: { permission: 'CONTRACTS_ACCESS' }
      },
       {
        path: 'app-conge-form',
        component: CongeFormComponent,
        canActivate: [AuthGuard, ModuleGuard],
        data: { permission: 'LEAVE_ACCESS' }
       
      },
      {
        path: 'chat',
        component: ChatComponent,
        canActivate: [AuthGuard, ModuleGuard],
        data: { permission: 'CONVERSATIONS_ACCESS' }
      },
      {
        path: 'app-chat-bot',
        component: ChatbotComponent,
        canActivate: [AuthGuard, ModuleGuard],
        data: { permission: 'CHATBOT_ACCESS' }
      },
      
         {
        path: 'app-absence',
        component: AbsenceTestComponent,
        canActivate: [AuthGuard, ModuleGuard],
        data: { permission: 'ABSENCES_ACCESS' }

      },
         {
        path: 'app-payroll',
        component: PayrollComponent,
        canActivate: [AuthGuard, ModuleGuard],
        data: { permission: 'PAYROLL_ACCESS' }

      },
      {
        path: 'app-settings',
        component: SettingsComponent,
        canActivate: [AuthGuard, ModuleGuard],
        
      }

    ]
  },
 
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: '**', redirectTo: '/login' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }