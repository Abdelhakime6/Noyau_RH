import { Component, OnDestroy, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Header } from '../../../template/header/header';
import { SidebarComponent } from '../../../template/sidebar/sidebar';
import { ChatbotComponent } from '../../components/chatbot/chat-bot';
import { LayoutService } from '../../../template/layout';
import { RouterOutlet } from '@angular/router';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-admin-main',
  standalone: true,
  imports: [CommonModule, Header, RouterOutlet, SidebarComponent,ChatbotComponent],
  templateUrl: './admin-main.html',
  styleUrl: './admin-main.css'
})
export class AdminMain implements OnDestroy {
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