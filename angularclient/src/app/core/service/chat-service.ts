import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { BehaviorSubject, Observable, catchError, throwError } from 'rxjs';
import { AuthService } from './auth-service';
import { Conversation, Message, MessageDto, ChatConnection, User } from '../../models/models';

declare var SockJS: any;
declare var Stomp: any;

@Injectable({
  providedIn: 'root'
})
export class ChatService {
  private readonly API_URL = 'http://localhost:8080/api/conversations';
  private readonly WS_URL = 'http://localhost:8080/ws';

  private stompClient: any = null;
  private connectionSubject = new BehaviorSubject<ChatConnection>({ connected: false });
  private messagesSubject = new BehaviorSubject<Message[]>([]);
  private conversationsSubject = new BehaviorSubject<Conversation[]>([]);
  private currentConversationSubject = new BehaviorSubject<Conversation | null>(null);

  public connection$ = this.connectionSubject.asObservable();
  public messages$ = this.messagesSubject.asObservable();
  public conversations$ = this.conversationsSubject.asObservable();
  public currentConversation$ = this.currentConversationSubject.asObservable();

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {
    console.log('ChatService initialized');
  }

  initializeWithUser(): void {
    const user = this.currentUser;
    if (user && user.id) {
      console.log('Initializing ChatService with user:', user);
      this.loadUserConversations();
    } else {
      console.warn('Cannot initialize ChatService: No current user found');
    }
  }

  private getHttpHeaders(): HttpHeaders {
    const token = this.authService.getToken();
    let headers = new HttpHeaders({
      'Content-Type': 'application/json'
    });
    
    if (token) {
      headers = headers.set('Authorization', `Bearer ${token}`);
    }
    
    return headers;
  }

  get currentUser(): any {
    return this.authService.getCurrentUser();
  }

  private handleError(error: any): Observable<never> {
    console.error('HTTP Error:', error);
    return throwError(() => error);
  }

  connect(): void {
    if (this.stompClient && this.stompClient.connected) {
      return;
    }

    const user = this.currentUser;
    if (!user || !user.id) {
      console.warn('Cannot connect to WebSocket: No current user');
      return;
    }

    console.log('Attempting to connect to WebSocket...', this.WS_URL);
    const socket = new SockJS(this.WS_URL);
    this.stompClient = Stomp.over(socket);

    this.stompClient.debug = (str: string) => {
      console.log('STOMP Debug:', str);
    };

    const token = this.authService.getToken();
    const headers: any = {};
    if (token) {
      headers['Authorization'] = `Bearer ${token}`;
    }

    this.stompClient.connect(
      headers,
      (frame: any) => {
        console.log('✅ Connected to WebSocket:', frame);
        this.connectionSubject.next({ connected: true });
        
        this.initializeWithUser();
      },
      (error: any) => {
        console.error('❌ WebSocket connection error:', error);
        this.connectionSubject.next({ connected: false, error: error.toString() });
        
        setTimeout(() => {
          console.log('Retrying WebSocket connection...');
          this.connect();
        }, 5000);
      }
    );
  }

  disconnect(): void {
    if (this.stompClient) {
      this.stompClient.disconnect();
      this.connectionSubject.next({ connected: false });
    }
  }

  subscribeToConversation(conversationId: number): void {
    if (!this.stompClient || !this.stompClient.connected) {
      console.error('WebSocket not connected');
      return;
    }

    this.stompClient.subscribe(`/topic/conversations/${conversationId}`, (message: any) => {
      const newMessage: Message = JSON.parse(message.body);
      const currentMessages = this.messagesSubject.value;
      this.messagesSubject.next([...currentMessages, newMessage]);
    });
  }

  sendMessage(messageDto: MessageDto): void {
    if (!this.stompClient || !this.stompClient.connected) {
      console.error('WebSocket not connected');
      return;
    }

    const user = this.currentUser;
    if (!user || !user.id) {
      console.error('Cannot send message: No current user');
      return;
    }

    this.stompClient.send('/app/chat/send', {}, JSON.stringify(messageDto));
  }

  loadUserConversations(): void {
    const user = this.currentUser;
    if (!user?.id) {
      console.warn('No current user found - cannot load conversations');
      console.log('Current user state:', user);
      return;
    }

    console.log('Loading conversations for user:', user.id);
    this.http.get<Conversation[]>(`${this.API_URL}/user/${user.id}`, {
      headers: this.getHttpHeaders()
    }).pipe(
      catchError(this.handleError.bind(this))
    ).subscribe({
      next: (conversations) => {
        console.log('Loaded conversations:', conversations);
        this.conversationsSubject.next(conversations);
      },
      error: (error) => {
        console.error('Error loading conversations:', error);
      }
    });
  }

  loadConversationMessages(conversationId: number): void {
    this.http.get<Message[]>(`${this.API_URL}/${conversationId}/messages`, {
      headers: this.getHttpHeaders()
    }).pipe(
      catchError(this.handleError.bind(this))
    ).subscribe({
      next: (messages) => {
        console.log('Loaded messages:', messages);
        this.messagesSubject.next(messages);
      },
      error: (error) => {
        console.error('Error loading messages:', error);
      }
    });
  }

  getAllUsers(): Observable<User[]> {
    console.log('Fetching all users...');
    return this.http.get<User[]>(`${this.API_URL}/users`, {
      headers: this.getHttpHeaders()
    }).pipe(
      catchError((error) => {
        console.error('Error fetching users:', error);
        return this.handleError(error);
      })
    );
  }

  createConversation(conversationDto: any): Observable<Conversation> {
    console.log('Creating conversation with data:', conversationDto);
    return this.http.post<Conversation>(`${this.API_URL}/create`, conversationDto, {
      headers: this.getHttpHeaders()
    }).pipe(
      catchError((error) => {
        console.error('Error creating conversation:', error);
        return this.handleError(error);
      })
    );
  }

  setCurrentConversation(conversation: Conversation): void {
    this.currentConversationSubject.next(conversation);
    this.loadConversationMessages(conversation.id);
    this.subscribeToConversation(conversation.id);
  }

  getConversationName(conversation: Conversation): string {
    if (conversation.isGroup) {
      return conversation.nom;
    }
    
    const currentUser = this.currentUser;
    if (!currentUser) {
      return 'Unknown';
    }
    
    const otherParticipant = conversation.participants.find(p => p.id !== currentUser.id);
    return otherParticipant ? `${otherParticipant.prenom} ${otherParticipant.nom}` : 'Unknown';
  }
  refreshConversations(): void {
    console.log('Refreshing conversations...');
    this.loadUserConversations();
  }
}