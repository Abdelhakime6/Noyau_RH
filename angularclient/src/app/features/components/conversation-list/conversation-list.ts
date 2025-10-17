import { Component, OnInit, OnDestroy, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Subscription } from 'rxjs';
import { ChatService } from '../../../core/service/chat-service';
import { Conversation } from '../../../models/models';
import { UserSelectionComponent } from '../user-selection/user-selection';

@Component({
  selector: 'app-conversation-list',
  standalone: true,
  imports: [CommonModule, UserSelectionComponent],
    templateUrl: './conversation-list.html',
  styleUrls:['./conversation-list.css']
})
export class ConversationListComponent implements OnInit, OnDestroy {
  @ViewChild('userSelection') userSelection!: UserSelectionComponent;
  
  conversations: Conversation[] = [];
  currentConversation: Conversation | null = null;
  isConnected = false;

  private subscriptions: Subscription[] = [];

  constructor(private chatService: ChatService) {}

  ngOnInit(): void {
    console.log('ConversationList - ngOnInit started');
    
    // First, check if we have a user
    const currentUser = this.chatService.currentUser;
    console.log('ConversationList - Current user:', currentUser);
    
    if (!currentUser || !currentUser.id) {
      console.error('ConversationList - No current user available');
      return;
    }

    // Connect to WebSocket (this will also initialize the service)
    this.chatService.connect();

    // Subscribe to conversations
    this.subscriptions.push(
      this.chatService.conversations$.subscribe(conversations => {
        console.log('ConversationList - Conversations updated:', conversations);
        this.conversations = conversations;
      })
    );

    // Subscribe to current conversation
    this.subscriptions.push(
      this.chatService.currentConversation$.subscribe(conversation => {
        this.currentConversation = conversation;
      })
    );

    // Subscribe to connection status
    this.subscriptions.push(
      this.chatService.connection$.subscribe(connection => {
        this.isConnected = connection.connected;
        console.log('ConversationList - Connection status:', this.isConnected);
      })
    );
  }

  ngOnDestroy(): void {
    this.subscriptions.forEach(sub => sub.unsubscribe());
    this.chatService.disconnect();
  }

  selectConversation(conversation: Conversation): void {
    this.chatService.setCurrentConversation(conversation);
  }

  openUserSelection(): void {
    this.userSelection.openModal();
  }

  onConversationCreated(): void {
    console.log('ConversationList - New conversation created, refreshing list');
    // Refresh conversations after a new one is created
    this.chatService.refreshConversations();
  }

  getConversationName(conversation: Conversation): string {
    return this.chatService.getConversationName(conversation);
  }
}