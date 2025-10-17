// 1. Fixed ChatbotComponent (chat-bot.component.ts)
import { Component, OnInit, OnDestroy, ViewChild, ElementRef, AfterViewChecked, HostListener } from '@angular/core';
import { ChatbotService, ChatMessage, ChatResponse } from '../../../core/service/chatbot-service'
import { Subscription } from 'rxjs';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-chat-bot',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="chat-popup-overlay" 
         *ngIf="isOpen && !isMinimized" 
         (click)="closeChat()">
    </div>
    
    <div class="chat-popup-container" 
         [class.open]="isOpen" 
         [class.minimized]="isMinimized">
      
      <!-- Chat Header -->
      <div class="chat-popup-header" (click)="toggleMinimize()">
        <div class="header-left">
          <div class="bot-avatar">
            <i class="material-icons">smart_toy</i>
          </div>
          <div class="header-info">
            <h4 class="bot-name">Assistant IA</h4>
            <div class="connection-status">
              <span class="status-dot" [class.connected]="isConnected"></span>
              <span class="status-text">{{ isConnected ? 'En ligne' : 'Hors ligne' }}</span>
            </div>
          </div>
        </div>
        
        <div class="header-actions">
          <button class="header-btn" (click)="$event.stopPropagation(); toggleMinimize()" 
                  [title]="isMinimized ? 'Agrandir' : 'Réduire'">
            <i class="material-icons">{{ isMinimized ? 'expand_more' : 'remove' }}</i>
          </button>
          <button class="header-btn close-btn" (click)="$event.stopPropagation(); closeChat()" 
                  title="Fermer">
            <i class="material-icons">close</i>
          </button>
        </div>
      </div>

      <!-- Chat Body -->
      <div class="chat-popup-body" *ngIf="!isMinimized">
        
        <!-- Messages Container -->
        <div class="messages-container" #messagesContainer>
          
          <!-- Welcome Message -->
          <div *ngIf="messages.length === 0 && !isLoading" class="welcome-message">
            <div class="welcome-content">
              <div class="welcome-icon">
                <i class="material-icons">smart_toy</i>
              </div>
              <h3>Bonjour ! 👋</h3>
              <p>Je suis votre assistant IA. Comment puis-je vous aider aujourd'hui ?</p>
              <div class="suggested-questions">
                <button class="suggestion-chip" (click)="sendSuggestion('Quelles sont les permissions admin ?')">
                  Permissions admin
                </button>
                <button class="suggestion-chip" (click)="sendSuggestion('Comment gérer les employés ?')">
                  Gestion employés  
                </button>
                <button class="suggestion-chip" (click)="sendSuggestion('Configuration RH')">
                  Config RH
                </button>
              </div>
            </div>
          </div>

          <!-- Messages -->
          <div *ngFor="let message of messages; trackBy: trackByMessage"
               class="message"
               [class.user-message]="message.role === 'user'"
               [class.bot-message]="message.role === 'bot'">
            
            <div class="message-avatar" *ngIf="message.role === 'bot'">
              <i class="material-icons">smart_toy</i>
            </div>
            
            <div class="message-bubble" [class.user-bubble]="message.role === 'user'">
              <div class="message-text">{{ message.message }}</div>
              <div class="message-time">{{ formatTimestamp(message.timestamp) }}</div>
            </div>
            
            <div class="message-avatar user-avatar" *ngIf="message.role === 'user'">
              <i class="material-icons">person</i>
            </div>
          </div>

          <!-- Typing Indicator -->
          <div *ngIf="isLoading" class="message bot-message">
            <div class="message-avatar">
              <i class="material-icons">smart_toy</i>
            </div>
            <div class="message-bubble typing-bubble">
              <div class="typing-indicator">
                <span></span>
                <span></span>
                <span></span>
              </div>
            </div>
          </div>

          <!-- Error Message -->
          <div *ngIf="error" class="error-message">
            <div class="error-content">
              <i class="material-icons error-icon">error_outline</i>
              <span class="error-text">{{ error }}</span>
              <button class="retry-btn" (click)="retryLastMessage()">
                <i class="material-icons">refresh</i>
                Réessayer
              </button>
            </div>
          </div>
        </div>

        <!-- Input Area -->
        <div class="chat-input-container">
          <div class="input-wrapper">
            <textarea
              #messageInput
              class="chat-input"
              [(ngModel)]="currentMessage"
              (keydown)="onKeyPress($event)"
              placeholder="Tapez votre message..."
              rows="1"
              [disabled]="isLoading"
              (input)="autoResize($event)">
            </textarea>
            <button
              class="send-button"
              (click)="sendMessage()"
              [disabled]="!currentMessage.trim() || isLoading"
              [title]="isLoading ? 'Envoi en cours...' : 'Envoyer'">
              <i class="material-icons">{{ isLoading ? 'hourglass_empty' : 'send' }}</i>
            </button>
          </div>
          
          <div class="input-actions">
            <button class="action-btn" (click)="clearConversation()" title="Nouvelle conversation">
              <i class="material-icons">refresh</i>
              Nouveau chat
            </button>
          </div>
        </div>
      </div>
    </div>
  `,
  styleUrls: ['./chat-bot.css']
})
export class ChatbotComponent implements OnInit, OnDestroy, AfterViewChecked {
  @ViewChild('messagesContainer') private messagesContainer!: ElementRef;
  @ViewChild('messageInput') private messageInput!: ElementRef;

  messages: ChatMessage[] = [];
  currentMessage: string = '';
  isLoading: boolean = false;
  isConnected: boolean = true;
  error: string = '';

  isOpen: boolean = false;
  isMinimized: boolean = false;
  
  private conversationSubscription?: Subscription;
  private popupSubscriptions: Subscription[] = [];

  constructor(private chatbotService: ChatbotService) {}

  ngOnInit(): void {
    // Subscribe to popup state
    this.popupSubscriptions.push(
      this.chatbotService.isOpen$.subscribe(isOpen => {
        this.isOpen = isOpen;
        if (isOpen && !this.isMinimized) {
          setTimeout(() => this.focusInput(), 300);
        }
      }),
      this.chatbotService.isMinimized$.subscribe(isMinimized => {
        this.isMinimized = isMinimized;
        if (!isMinimized && this.isOpen) {
          setTimeout(() => this.focusInput(), 300);
        }
      })
    );

    // THIS WAS MISSING - Subscribe to conversation messages
    this.conversationSubscription = this.chatbotService.conversation$.subscribe(
      messages => {
        this.messages = messages;
        this.scrollToBottom();
      }
    );

    this.checkConnection();
  }

  ngOnDestroy(): void {
    this.conversationSubscription?.unsubscribe();
    this.popupSubscriptions.forEach(sub => sub.unsubscribe());
  }

  ngAfterViewChecked(): void {
    this.scrollToBottom();
  }

  @HostListener('document:keydown.escape')
  onEscapeKey(): void {
    if (this.isOpen && !this.isMinimized) {
      this.closeChat();
    }
  }

  closeChat(): void {
    this.chatbotService.closeChat();
  }

  toggleMinimize(): void {
    this.chatbotService.toggleMinimize();
  }

  sendMessage(): void {
    if (!this.currentMessage.trim() || this.isLoading) {
      return;
    }

    const message = this.currentMessage.trim();
    this.currentMessage = '';
    this.isLoading = true;
    this.error = '';

    if (this.messageInput) {
      this.messageInput.nativeElement.style.height = 'auto';
    }

    this.chatbotService.sendMessageAndUpdateConversation(message).subscribe({
      next: (response: ChatResponse) => {
        this.chatbotService.addBotResponseToConversation(response);
        this.isLoading = false;
        this.isConnected = true;
        this.focusInput();
      },
      error: (error) => {
        this.error = error;
        this.isLoading = false;
        this.isConnected = false;
        console.error('Error sending message:', error);
      }
    });
  }

  sendSuggestion(suggestion: string): void {
    this.currentMessage = suggestion;
    this.sendMessage();
  }

  onKeyPress(event: KeyboardEvent): void {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.sendMessage();
    }
  }

  autoResize(event: any): void {
    const textarea = event.target;
    textarea.style.height = 'auto';
    textarea.style.height = Math.min(textarea.scrollHeight, 120) + 'px';
  }

  clearConversation(): void {
    this.chatbotService.clearCurrentConversation();
    this.error = '';
  }

  retryLastMessage(): void {
    if (this.messages.length > 0) {
      const lastUserMessage = [...this.messages]
        .reverse()
        .find(msg => msg.role === 'user');
      
      if (lastUserMessage) {
        this.sendMessageWithText(lastUserMessage.message);
      }
    }
  }

  private sendMessageWithText(message: string): void {
    this.isLoading = true;
    this.error = '';

    this.chatbotService.sendMessageAndUpdateConversation(message).subscribe({
      next: (response: ChatResponse) => {
        this.chatbotService.addBotResponseToConversation(response);
        this.isLoading = false;
        this.isConnected = true;
      },
      error: (error) => {
        this.error = error;
        this.isLoading = false;
        this.isConnected = false;
        console.error('Error sending message:', error);
      }
    });
  }

  private checkConnection(): void {
    this.chatbotService.checkHealth().subscribe({
      next: () => {
        this.isConnected = true;
      },
      error: () => {
        this.isConnected = false;
      }
    });
  }

  trackByMessage(index: number, message: ChatMessage): string {
    return `${message.role}-${message.timestamp}-${index}`;
  }

  private scrollToBottom(): void {
    if (this.messagesContainer && this.isOpen && !this.isMinimized) {
      setTimeout(() => {
        const element = this.messagesContainer.nativeElement;
        element.scrollTop = element.scrollHeight;
      }, 100);
    }
  }

  private focusInput(): void {
    if (this.messageInput && this.isOpen && !this.isMinimized) {
      setTimeout(() => {
        this.messageInput.nativeElement.focus();
      }, 100);
    }
  }

  formatTimestamp(timestamp: string): string {
    const date = new Date(timestamp);
    return date.toLocaleTimeString([], { 
      hour: '2-digit', 
      minute: '2-digit'
    });
  }

  getCurrentSessionId(): string {
    return this.chatbotService.getCurrentSessionId() || 'No session';
  }
}

// 2. You need to add the chatbot component to your main layouts
// In AdminMain component (admin-main.component.html):
/*
<div class="admin-layout">
  <app-header></app-header>
  <app-sidebar></app-sidebar>
  <main class="main-content">
    <router-outlet></router-outlet>
  </main>
  <!-- ADD THIS LINE -->
  <app-chat-bot></app-chat-bot>
</div>
*/

// 3. In RhMain component (rh-main.component.html):
/*
<div class="rh-layout">
  <app-header></app-header>
  <app-sidebar></app-sidebar>
  <main class="main-content">
    <router-outlet></router-outlet>
  </main>
  <!-- ADD THIS LINE -->
  <app-chat-bot></app-chat-bot>
</div>
*/

// 4. In EmployeMain component (employe-main.component.html):
/*
<div class="employee-layout">
  <app-header></app-header>
  <app-sidebar></app-sidebar>
  <main class="main-content">
    <router-outlet></router-outlet>
  </main>
  <!-- ADD THIS LINE -->
  <app-chat-bot></app-chat-bot>
</div>
*/

// 5. Update your routing - REMOVE the chatbot routes as it's now a popup component:
/*
Remove these from your routes:
{
  path: 'app-chat-bot',
  component: ChatbotComponent,
  canActivate: [AuthGuard]
}
*/

// 6. Import ChatbotComponent in your main layout components:
/*
// In admin-main.component.ts, rh-main.component.ts, employe-main.component.ts:
import { ChatbotComponent } from '../path-to-chatbot/chat-bot.component';

@Component({
  // ...
  imports: [CommonModule, RouterOutlet, Header, Sidebar, ChatbotComponent], // Add ChatbotComponent here
  // ...
})
*/