// src/app/components/chat-container/chat-container.component.ts

import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ConversationListComponent } from '../conversation-list/conversation-list';
import { ChatWindowComponent } from '../chat-window/chat-window';

@Component({
  selector: 'app-chat-container',
  standalone: true,
  imports: [CommonModule, ConversationListComponent, ChatWindowComponent],
   templateUrl: './chat-container.html',
  styleUrls:['./chat-container.css']
})
export class ChatContainerComponent {}