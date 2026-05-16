# AI-Powered Interview Preparation & Evaluation System

Frontend-first interview prep app built with React.js + Vite. It runs in browser-only mode (no backend required) using localStorage for auth, resumes, interviews, and analytics.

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

The Orchids startup command auto-installs and starts the frontend dev server.

For backend configuration, copy `.env.example` to `.env` and fill values as needed.

Open:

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
