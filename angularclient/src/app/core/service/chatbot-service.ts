// chatbot.service.ts
import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError, BehaviorSubject } from 'rxjs';
import { catchError, retry } from 'rxjs/operators';

export interface ChatMessage {
  role: 'user' | 'bot';
  message: string;
  timestamp: string;
}

export interface ChatRequest {
  message: string;
  sessionId?: string;
}

export interface ChatResponse {
  response: string;
  sessionId: string;
  timestamp: string;
}

export interface ConversationHistory {
  sessionId: string;
  messages: ChatMessage[];
}

const CHATBOT_API_URL = 'http://localhost:8080/api/chatbot';
@Injectable({
  providedIn: 'root'
})
export class ChatbotService {
  private conversationSubject = new BehaviorSubject<ChatMessage[]>([]);

  private currentSessionId: string | null = null;

  public conversation$ = this.conversationSubject.asObservable();

   private isOpenSubject = new BehaviorSubject<boolean>(false);
  public isOpen$ = this.isOpenSubject.asObservable();

  private isMinimizedSubject = new BehaviorSubject<boolean>(false);
  public isMinimized$ = this.isMinimizedSubject.asObservable();

  constructor(private http: HttpClient) {
    this.generateNewSession();
  }

  sendMessage(message: string): Observable<ChatResponse> {
    const request: ChatRequest = {
      message: message,
      sessionId: this.currentSessionId || undefined
    };

    return this.http.post<ChatResponse>(`${CHATBOT_API_URL}/chat`, request)
      .pipe(
        retry(2),
        catchError(this.handleError)
      );
  }

  sendMessageAndUpdateConversation(message: string): Observable<ChatResponse> {
    const userMessage: ChatMessage = {
      role: 'user',
      message: message,
      timestamp: new Date().toISOString()
    };
    this.addMessageToConversation(userMessage);

    return this.sendMessage(message).pipe(
      catchError((error) => {
        this.removeLastMessage();
        return throwError(error);
      })
    );
  }

  addBotResponseToConversation(response: ChatResponse): void {
    const botMessage: ChatMessage = {
      role: 'bot',
      message: response.response,
      timestamp: response.timestamp
    };
    this.addMessageToConversation(botMessage);
    
    if (response.sessionId !== this.currentSessionId) {
      this.currentSessionId = response.sessionId;
    }
  }

  private addMessageToConversation(message: ChatMessage): void {
    const currentMessages = this.conversationSubject.value;
    this.conversationSubject.next([...currentMessages, message]);
  }

  private removeLastMessage(): void {
    const currentMessages = this.conversationSubject.value;
    if (currentMessages.length > 0) {
      this.conversationSubject.next(currentMessages.slice(0, -1));
    }
  }

  getConversationHistory(sessionId: string): Observable<ConversationHistory> {
    return this.http.get<ConversationHistory>(`${CHATBOT_API_URL}/conversation/${sessionId}`)
      .pipe(
        catchError(this.handleError)
      );
  }

  deleteConversation(sessionId: string): Observable<any> {
    return this.http.delete(`${CHATBOT_API_URL}/conversation/${sessionId}`)
      .pipe(
        catchError(this.handleError)
      );
  }

  clearCurrentConversation(): void {
    this.conversationSubject.next([]);
    this.generateNewSession();
  }

  deleteCurrentConversation(): Observable<any> {
    if (this.currentSessionId) {
      return this.deleteConversation(this.currentSessionId).pipe(
        catchError(() => {
          this.clearCurrentConversation();
          return throwError('Failed to delete conversation on server, but cleared locally');
        })
      );
    } else {
      this.clearCurrentConversation();
      return throwError('No active conversation to delete');
    }
  }

  getCurrentSessionId(): string | null {
    return this.currentSessionId;
  }

  private generateNewSession(): void {
    this.currentSessionId = null; 
  }

  checkHealth(): Observable<any> {
    return this.http.get(`${CHATBOT_API_URL}/health`)
      .pipe(
        catchError(this.handleError)
      );
  }

  private handleError(error: HttpErrorResponse) {
    let errorMessage = 'An unknown error occurred';
    
    if (error.error instanceof ErrorEvent) {
      errorMessage = `Error: ${error.error.message}`;
    } else {
      if (error.status === 0) {
        errorMessage = 'Unable to connect to the server. Please check your internet connection.';
      } else if (error.status >= 400 && error.status < 500) {
        errorMessage = error.error?.error || error.error?.message || `Client error: ${error.status}`;
      } else if (error.status >= 500) {
        errorMessage = error.error?.error || error.error?.message || 'Server error. Please try again later.';
      } else {
        errorMessage = `HTTP Error: ${error.status} - ${error.statusText}`;
      }
    }
    
    console.error('ChatbotService Error:', error);
    return throwError(errorMessage);
  }

  openChat(): void {
    this.isOpenSubject.next(true);
    this.isMinimizedSubject.next(false);
  }

  closeChat(): void {
    this.isOpenSubject.next(false);
  }

  toggleMinimize(): void {
    this.isMinimizedSubject.next(!this.isMinimizedSubject.value);
  }

  minimizeChat(): void {
    this.isMinimizedSubject.next(true);
  }

  get isOpen(): boolean {
    return this.isOpenSubject.value;
  }

  get isMinimized(): boolean {
    return this.isMinimizedSubject.value;
  }
}