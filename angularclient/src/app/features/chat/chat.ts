import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ChatContainerComponent } from '../../features/components/chat-container/chat-container';

@Component({
  selector: 'app-chat',
  standalone: true,
  imports: [CommonModule, ChatContainerComponent],
  templateUrl: './chat.html',
  styleUrls:['./chat.css']
})
export class ChatComponent {}