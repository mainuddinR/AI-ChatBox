# ChatBox AI

A small full-stack chatbot app with Angular, Spring Boot, MongoDB, and a local open-source LLM through Ollama.

## Features

- JWT-based login and registration
- Per-user chat history stored in MongoDB
- Local LLM integration through Ollama
- Angular chat interface with saved conversation history

## Tech Stack

- Frontend: Angular
- Backend: Spring Boot
- Database: MongoDB at `mongodb://localhost:27017/chatbox`
- Model runtime: Ollama with `phi3:mini`

## Prerequisites

- Java 17+
- Node.js 18+
- MongoDB running locally on port 27017
- Ollama installed locally

Pull the model before running the app:

```bash
ollama pull phi3:mini
```

## Backend Setup

From the `backend` folder:

```bash
mvn spring-boot:run
```

The backend runs on `http://localhost:8080`.

## Frontend Setup

From the `frontend` folder:

```bash
npm install
npm start
```

The Angular app runs on `http://localhost:4200`.

## Usage

1. Register a new user or log in with an existing account.
2. Ask the chatbot any question.
3. Reopen the app later and log in again to see your previous conversations.

## Configuration

Backend settings are in `backend/src/main/resources/application.yml`.

If needed, change the MongoDB URI, JWT secret, or Ollama model there.
