import { Component, OnInit, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ChatService } from '../../../core/service/chat-service';
import { User } from '../../../models/models';

@Component({
  selector: 'app-user-selection',
  standalone: true,
  imports: [CommonModule, FormsModule],
    templateUrl: './user-selection.html',
  styleUrls:['./user-selection.css']
})
export class UserSelectionComponent implements OnInit {
  @Output() conversationCreated = new EventEmitter<void>();
  
  showModal = false;
  users: User[] = [];
  filteredUsers: User[] = [];
  selectedUsers: number[] = [];
  searchTerm = '';
  isGroupChat = false;
  groupName = '';
  currentUser: any;
  isLoading = false;
  isCreating = false;

  constructor(private chatService: ChatService) {}

  ngOnInit(): void {
    console.log('🔍 UserSelection - ngOnInit called');
    // Get current user
    this.currentUser = this.chatService.currentUser;
    console.log('🔍 UserSelection - Current user from ChatService:', this.currentUser);
    
    if (!this.currentUser || !this.currentUser.id) {
      console.error('🔍 UserSelection - No current user available!');
    }
  }

  openModal(): void {
    console.log('🔍 UserSelection - Opening modal');
    this.showModal = true;
    this.resetForm();
    this.loadUsers(); // Reload users when opening modal
  }

  closeModal(): void {
    console.log('🔍 UserSelection - Closing modal');
    this.showModal = false;
    this.resetForm();
  }

  loadUsers(): void {
    console.log('🔍 UserSelection - Loading users...');
    
    // Check current user again
    this.currentUser = this.chatService.currentUser;
    if (!this.currentUser || !this.currentUser.id) {
      console.error('🔍 UserSelection - Cannot load users: No current user');
      return;
    }

    this.isLoading = true;
    this.chatService.getAllUsers().subscribe({
      next: (users) => {
        console.log('🔍 UserSelection - Raw users received:', users);
        console.log('🔍 UserSelection - Current user ID:', this.currentUser?.id);
        
        // Filter out current user
        this.users = users.filter(user => {
          const shouldInclude = user.id !== this.currentUser?.id;
          console.log(`🔍 User ${user.id} (${user.prenom} ${user.nom}) - Include: ${shouldInclude}`);
          return shouldInclude;
        });
        
        this.filteredUsers = [...this.users];
        this.isLoading = false;
        console.log('🔍 UserSelection - Filtered users (excluding current):', this.users);
        console.log('🔍 UserSelection - Total users available for conversation:', this.users.length);
      },
      error: (error) => {
        console.error('🔍 UserSelection - Error loading users:', error);
        console.error('🔍 UserSelection - Error details:', {
          status: error.status,
          message: error.message,
          url: error.url
        });
        this.isLoading = false;
      }
    });
  }

  toggleUser(user: User): void {
    console.log('🔍 UserSelection - Toggling user:', user);
    const index = this.selectedUsers.indexOf(user.id);
    if (index > -1) {
      this.selectedUsers.splice(index, 1);
      console.log('🔍 UserSelection - Removed user from selection');
    } else {
      this.selectedUsers.push(user.id);
      console.log('🔍 UserSelection - Added user to selection');
    }
    
    console.log('🔍 UserSelection - Selected users:', this.selectedUsers);

    // Auto-enable group chat if more than 1 user selected
    if (this.selectedUsers.length > 1 && !this.isGroupChat) {
      this.isGroupChat = true;
      console.log('🔍 UserSelection - Auto-enabled group chat');
    }
  }

  createConversation(): void {
    console.log('🔍 UserSelection - Creating conversation...');
    if (this.selectedUsers.length === 0) {
      console.error('🔍 UserSelection - No users selected!');
      return;
    }

    // Double-check current user
    this.currentUser = this.chatService.currentUser;
    if (!this.currentUser || !this.currentUser.id) {
      console.error('🔍 UserSelection - Cannot create conversation: No current user');
      return;
    }

    this.isCreating = true;

    // Add current user to participants
    const participantIds = [...this.selectedUsers, this.currentUser.id];
    console.log('🔍 UserSelection - All participant IDs:', participantIds);

    const conversationDto = {
      participantIds,
      isGroup: this.isGroupChat,
      nom: this.isGroupChat ? this.groupName : null
    };

    console.log('🔍 UserSelection - Conversation DTO:', conversationDto);

    this.chatService.createConversation(conversationDto).subscribe({
      next: (conversation) => {
        console.log('🔍 UserSelection - Conversation created successfully:', conversation);
        this.isCreating = false;
        this.closeModal();
        
        // Emit event to parent component
        this.conversationCreated.emit();
      },
      error: (error) => {
        console.error('🔍 UserSelection - Error creating conversation:', error);
        console.error('🔍 UserSelection - Error details:', {
          status: error.status,
          message: error.message,
          url: error.url,
          error: error.error
        });
        this.isCreating = false;
      }
    });
  }

  private resetForm(): void {
    console.log('🔍 UserSelection - Resetting form');
    this.selectedUsers = [];
    this.searchTerm = '';
    this.isGroupChat = false;
    this.groupName = '';
    this.filteredUsers = [...this.users];
    this.isLoading = false;
    this.isCreating = false;
  }

  // Filter users based on search term
  filterUsers(): void {
    console.log('🔍 UserSelection - Filtering users with term:', this.searchTerm);
    if (this.searchTerm.trim()) {
      this.filteredUsers = this.users.filter(user =>
        user.nom.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        user.prenom.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        user.email.toLowerCase().includes(this.searchTerm.toLowerCase())
      );
    } else {
      this.filteredUsers = [...this.users];
    }
    console.log('🔍 UserSelection - Filtered results:', this.filteredUsers.length);
  }
}