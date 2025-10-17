import { Component, OnDestroy, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Header } from '../../../template/header/header';
import { SidebarComponent } from '../../../template/sidebar/sidebar';
import { LayoutService } from '../../../template/layout';
import { Subscription } from 'rxjs';
import { ChatbotComponent } from '../../components/chatbot/chat-bot';
import { RouterOutlet } from '@angular/router';
@Component({
  selector: 'app-employe-main',
  imports: [CommonModule, Header, SidebarComponent, RouterOutlet, ChatbotComponent],
  templateUrl: './employe-main.html',
  styleUrl: './employe-main.css'
})
export class EmployeMain {
  sidebarOpen = false;
  isMobile = false;
  private subscription: Subscription = new Subscription();

  constructor(private layoutService: LayoutService) {
    this.checkMobile();
    
    this.subscription.add(
      this.layoutService.getSidebarState().subscribe(state => {
        this.sidebarOpen = state;
      })
    );
  }

  @HostListener('window:resize', ['$event'])
  onResize(event: any) {
    this.checkMobile();
  }

  private checkMobile(): void {
    this.isMobile = window.innerWidth <= 768;
  }

  closeSidebar(): void {
    if (this.isMobile) {
      this.layoutService.closeSidebar();
    }
  }

  ngOnDestroy(): void {
    this.subscription.unsubscribe();
  }
}