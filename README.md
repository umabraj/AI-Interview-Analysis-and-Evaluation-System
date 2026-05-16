# AI-Powered Interview Preparation & Evaluation System

Full-stack interview preparation app built with React.js, Vite, Spring Boot, JWT authentication, and database-backed resume/interview analytics.

## Features

- User registration, login, logout, protected routes, JWT auth, BCrypt password hashing.
- Resume PDF upload with Apache PDFBox text extraction and skill detection.
- AI or mock interview question generation by role, difficulty, and resume skills.
- Mock interview screen with one question at a time, timer-friendly layout, text answers, and Web Speech API voice-to-text.
- Answer evaluation using technical keywords, answer length, grammar proxy, and relevance scoring.
- Analytics dashboard with cards, bar chart, line chart, doughnut chart, recommendations, and dark/light mode.
- Admin dashboard for users, interview analytics, question categories, and reports.
- AI chatbot assistant with OpenAI/Gemini provider support and local fallback.

## Project Structure

```text
frontend/
  src/components
  src/pages
  src/services
  src/charts
  src/auth
  src/utils
backend/
  src/main/java/com/interviewprep/app/controller
  src/main/java/com/interviewprep/app/service
  src/main/java/com/interviewprep/app/repository
  src/main/java/com/interviewprep/app/entity
  src/main/java/com/interviewprep/app/dto
  src/main/java/com/interviewprep/app/security
  src/main/java/com/interviewprep/app/config
  src/main/java/com/interviewprep/app/ai
database/schema.sql
docs/API_ENDPOINTS.md
```

## Setup

### Prerequisites

- Java 21
- Maven
- Node.js and npm

For backend configuration, copy `.env.example` to `.env` and fill values as needed.

### Run Backend

```powershell
cd D:\Project\backend
java "-Dclassworlds.conf=C:\Maven\apache-maven-3.9.6\bin\m2.conf" "-Dmaven.home=C:\Maven\apache-maven-3.9.6" "-Dmaven.multiModuleProjectDirectory=D:\Project\backend" -classpath "C:\Maven\apache-maven-3.9.6\boot\plexus-classworlds-2.7.0.jar" org.codehaus.plexus.classworlds.launcher.Launcher spring-boot:run
```

The backend runs on:

```text
http://localhost:8080
```

### Run Frontend

Open a second terminal:

```bash
cd frontend
npm install
npm run dev
```

The frontend runs on:

```text
http://localhost:5173
```

## JWT Flow

1. Frontend calls `/api/auth/register` or `/api/auth/login`.
2. Backend validates credentials, hashes passwords with BCrypt on registration, and returns a signed JWT.
3. Frontend stores `token` and `user` in `localStorage`.
4. Axios attaches `Authorization: Bearer <token>` to protected API calls.
5. Spring Security validates JWT through `JwtAuthenticationFilter`.
6. `/api/admin/**` requires `ROLE_ADMIN`; all other application APIs require authentication.

## Roles

- The first registered account becomes `ADMIN`.
- Later accounts become `USER`.

## Presentation Notes

- Upload a PDF resume first so question generation can use extracted skills.
- Start a mock interview from the Interview page.
- Submit answers to populate analytics and recommendations.
- Use Chrome or Edge for Web Speech API support.
