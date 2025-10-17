// src/app/models/models.ts

export interface User {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  userTypeId: number;
  isActive?: boolean;
  createdAt?: Date;
  updatedAt?: Date;
}

export interface Conversation {
  id: number;
  isGroup: boolean;
  nom: string;
  participants: User[];
}

export interface Message {
  id: number;
  expediteur: User;
  conversation: Conversation;
  content: string;
  timestamp: string;
  status: MessageStatus;
}

export interface MessageDto {
  expId: number;
  conversationId: number;
  content: string;
}

export enum MessageStatus {
  SENT = 'SENT',
  DELIVERED = 'DELIVERED',
  READ = 'READ'
}

export interface ChatConnection {
  connected: boolean;
  error?: string;
}

export interface PermissionDto {
  id: number;
  action: string;
  description?: string;
}

export interface UserPermissionsDto {
  userId: number;
  userEmail: string;
  userName: string;
  userTypeId: number;
  profileTypeName: string;
  profilePermissions: PermissionDto[];
  additionalPermissions: PermissionDto[];
  availablePermissions: PermissionDto[];
}

export interface UpdateUserPermissionsRequest {
  additionalPermissionIds: number[];
}
