import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';

import { environment } from '../environments/environment';
import { AuthRequest, AuthResponse } from './models';

export interface StoredSession {
  token: string;
  username: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly storageKey = 'chatbox.session';
  private readonly sessionSubject = new BehaviorSubject<StoredSession | null>(this.readSession());

  constructor(private readonly http: HttpClient) {
  }

  get token(): string | null {
    return this.sessionSubject.value?.token ?? null;
  }

  get username(): string | null {
    return this.sessionSubject.value?.username ?? null;
  }

  get isAuthenticated(): boolean {
    return this.sessionSubject.value !== null;
  }

  login(request: AuthRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${environment.apiBaseUrl}/auth/login`, request).pipe(
      tap((response) => this.storeSession(response))
    );
  }

  register(request: AuthRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${environment.apiBaseUrl}/auth/register`, request).pipe(
      tap((response) => this.storeSession(response))
    );
  }

  logout(): void {
    localStorage.removeItem(this.storageKey);
    this.sessionSubject.next(null);
  }

  private storeSession(response: AuthResponse): void {
    const session: StoredSession = {
      token: response.token,
      username: response.username
    };
    localStorage.setItem(this.storageKey, JSON.stringify(session));
    this.sessionSubject.next(session);
  }

  private readSession(): StoredSession | null {
    const rawSession = localStorage.getItem(this.storageKey);
    if (!rawSession) {
      return null;
    }

    try {
      return JSON.parse(rawSession) as StoredSession;
    } catch {
      localStorage.removeItem(this.storageKey);
      return null;
    }
  }
}
