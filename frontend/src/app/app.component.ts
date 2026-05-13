import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';

import { AuthService } from './auth.service';
import { ChatApiService } from './chat-api.service';
import { ChatRequest, ConversationSummary, MessageDto } from './models';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit {
  authMode: 'login' | 'register' = 'login';
  authError = '';
  authLoading = false;
  chatError = '';
  loadingHistory = false;
  sendingMessage = false;
  sessions: ConversationSummary[] = [];
  messages: MessageDto[] = [];
  selectedSessionId: string | null = null;
  selectedTitle = 'New conversation';

  authForm!: FormGroup;
  chatForm!: FormGroup;

  constructor(
    private readonly fb: FormBuilder,
    public readonly authService: AuthService,
    private readonly chatApi: ChatApiService
  ) {
  }

  ngOnInit(): void {
    this.authForm = this.fb.group({
      username: ['', [Validators.required, Validators.minLength(3)]],
      password: ['', [Validators.required, Validators.minLength(6)]]
    });

    this.chatForm = this.fb.group({
      message: ['', [Validators.required, Validators.minLength(1)]]
    });

    if (this.authService.isAuthenticated) {
      this.loadHistory(true);
    }
  }

  get usernameControl() {
    return this.authForm.controls['username'];
  }

  get passwordControl() {
    return this.authForm.controls['password'];
  }

  get messageControl() {
    return this.chatForm.controls['message'];
  }

  submitAuth(): void {
    if (this.authForm.invalid || this.authLoading) {
      this.authForm.markAllAsTouched();
      return;
    }

    const { username, password } = this.authForm.getRawValue();
    const request = {
      username: (username ?? '').trim(),
      password: password ?? ''
    };

    this.authError = '';
    this.authLoading = true;

    const authRequest$ = this.authMode === 'login'
      ? this.authService.login(request)
      : this.authService.register(request);

    authRequest$.pipe(finalize(() => (this.authLoading = false))).subscribe({
      next: () => {
        this.authForm.reset();
        this.loadHistory(true);
      },
      error: (error) => {
        this.authError = this.extractError(error);
      }
    });
  }

  switchAuthMode(mode: 'login' | 'register'): void {
    this.authMode = mode;
    this.authError = '';
  }

  logout(): void {
    this.authService.logout();
    this.sessions = [];
    this.messages = [];
    this.selectedSessionId = null;
    this.selectedTitle = 'New conversation';
    this.chatError = '';
    this.authForm.reset();
    this.chatForm.reset();
  }

  loadHistory(selectLatest = false): void {
    this.loadingHistory = true;
    this.chatError = '';

    this.chatApi.getHistory().pipe(finalize(() => (this.loadingHistory = false))).subscribe({
      next: (sessions) => {
        this.sessions = sessions;
        if (sessions.length === 0) {
          this.startNewConversation();
          return;
        }

        if (selectLatest || !this.selectedSessionId) {
          this.openConversation(sessions[0].sessionId);
        }
      },
      error: (error) => {
        this.chatError = this.extractError(error);
      }
    });
  }

  startNewConversation(): void {
    this.selectedSessionId = null;
    this.selectedTitle = 'New conversation';
    this.messages = [];
    this.chatForm.reset();
  }

  openConversation(sessionId: string): void {
    this.selectedSessionId = sessionId;
    this.chatError = '';
    this.chatApi.getConversation(sessionId).subscribe({
      next: (conversation) => {
        this.selectedTitle = conversation.title;
        this.messages = conversation.messages;
      },
      error: (error) => {
        this.chatError = this.extractError(error);
      }
    });
  }

  sendMessage(): void {
    if (this.chatForm.invalid || this.sendingMessage) {
      this.chatForm.markAllAsTouched();
      return;
    }

    const message = (this.messageControl.value ?? '').trim();
    if (!message) {
      return;
    }

    const request: ChatRequest = {
      sessionId: this.selectedSessionId,
      message
    };

    this.sendingMessage = true;
    this.chatError = '';
    this.messages = [...this.messages, {
      role: 'user',
      content: message,
      createdAt: new Date().toISOString()
    }];
    this.chatForm.reset();

    this.chatApi.sendMessage(request).pipe(finalize(() => (this.sendingMessage = false))).subscribe({
      next: (response) => {
        this.selectedSessionId = response.sessionId;
        this.selectedTitle = response.title;
        this.messages = response.messages;
        this.loadHistory(false);
      },
      error: (error) => {
        this.chatError = this.extractError(error);
        this.messages = this.messages.filter((_, index) => index !== this.messages.length - 1);
      }
    });
  }

  trackBySessionId(_: number, session: ConversationSummary): string {
    return session.sessionId;
  }

  trackByMessageIndex(index: number): number {
    return index;
  }

  private extractError(error: unknown): string {
    const response = error as { error?: { message?: string }; message?: string };
    return response.error?.message || response.message || 'Something went wrong';
  }
}
