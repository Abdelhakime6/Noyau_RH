import { Component, OnInit, OnDestroy, ViewChild, ElementRef, AfterViewChecked } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subscription } from 'rxjs';
import { ChatService } from '../../../core/service/chat-service';
import { Message, Conversation, MessageDto } from '../../../models/models';
import { NgIf } from '@angular/common';

@Component({
  selector: 'app-chat-window',
  standalone: true,
  imports: [CommonModule, FormsModule],
    templateUrl: './chat-window.html',
  styleUrls:['./chat-window.css']
})
export class ChatWindowComponent implements OnInit, OnDestroy, AfterViewChecked {
  @ViewChild('messagesContainer') private messagesContainer!: ElementRef;

  messages: Message[] = [];
  currentConversation: Conversation | null = null;
  newMessage = '';
  isConnected = false;
  private currentUser: any;

  private subscriptions: Subscription[] = [];
  private shouldScrollToBottom = false;

  constructor(private chatService: ChatService) {
    this.currentUser = this.chatService.currentUser;
  }

  ngOnInit(): void {
    // Subscribe to messages
    this.subscriptions.push(
      this.chatService.messages$.subscribe((messages: Message[]) => {
        this.messages = messages;
        this.shouldScrollToBottom = true;
      })
    );

    // Subscribe to current conversation
    this.subscriptions.push(
      this.chatService.currentConversation$.subscribe((conversation: Conversation | null) => {
        this.currentConversation = conversation;
        this.messages = []; 
      })
    );

    // Subscribe to connection status
    this.subscriptions.push(
      this.chatService.connection$.subscribe((connection: any) => {
        this.isConnected = connection.connected;
      })
    );
  }

  ngAfterViewChecked(): void {
    if (this.shouldScrollToBottom) {
      this.scrollToBottom();
      this.shouldScrollToBottom = false;
    }
  }

  ngOnDestroy(): void {
    this.subscriptions.forEach(sub => sub.unsubscribe());
  }

  sendMessage(): void {
    if (!this.newMessage.trim() || !this.currentConversation || !this.isConnected) {
      return;
    }

    const messageDto: MessageDto = {
      expId: this.currentUser.id,
      conversationId: this.currentConversation.id,
      content: this.newMessage.trim()
    };

    this.chatService.sendMessage(messageDto);
    this.newMessage = '';
  }

  isOwnMessage(message: Message): boolean {
    return message.expediteur.id === this.currentUser?.id;
  }

  getConversationName(conversation: Conversation): string {
    return this.chatService.getConversationName(conversation);
  }

  formatTime(timestamp: string): string {
    const date = new Date(timestamp);
    return date.toLocaleTimeString('en-US', { 
      hour: '2-digit', 
      minute: '2-digit' 
    });
  }

  getStatusIcon(status: string): string {
    switch (status) {
      case 'SENT': return '✓';
      case 'DELIVERED': return '✓✓';
      case 'READ': return '✓✓';
      default: return '';
    }
  }

  private scrollToBottom(): void {
    try {
      if (this.messagesContainer && this.messagesContainer.nativeElement) {
        this.messagesContainer.nativeElement.scrollTop = this.messagesContainer.nativeElement.scrollHeight;
      }
    } catch (err) {
    }
  }
}