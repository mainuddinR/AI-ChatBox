import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../environments/environment';
import { ChatRequest, ChatResponse, ConversationDetail, ConversationSummary } from './models';

@Injectable({ providedIn: 'root' })
export class ChatApiService {
  constructor(private readonly http: HttpClient) {
  }

  getHistory(): Observable<ConversationSummary[]> {
    return this.http.get<ConversationSummary[]>(`${environment.apiBaseUrl}/history`);
  }

  getConversation(sessionId: string): Observable<ConversationDetail> {
    return this.http.get<ConversationDetail>(`${environment.apiBaseUrl}/history/${sessionId}`);
  }

  sendMessage(request: ChatRequest): Observable<ChatResponse> {
    return this.http.post<ChatResponse>(`${environment.apiBaseUrl}/chat`, request);
  }
}
