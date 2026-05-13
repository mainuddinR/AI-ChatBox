export interface AuthRequest {
  username: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  username: string;
}

export interface ChatRequest {
  sessionId: string | null;
  message: string;
}

export interface MessageDto {
  role: string;
  content: string;
  createdAt: string;
}

export interface ChatResponse {
  sessionId: string;
  title: string;
  assistantMessage: string;
  messages: MessageDto[];
  updatedAt: string;
}

export interface ConversationSummary {
  sessionId: string;
  title: string;
  updatedAt: string;
  messageCount: number;
}

export interface ConversationDetail {
  sessionId: string;
  title: string;
  updatedAt: string;
  messages: MessageDto[];
}
