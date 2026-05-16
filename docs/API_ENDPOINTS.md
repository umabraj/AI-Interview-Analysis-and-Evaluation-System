# API Endpoints

Base URL: `http://localhost:8080/api`

## Authentication

- `POST /auth/register`
  - Body: `{ "name": "Student", "email": "student@example.com", "password": "secret" }`
  - Returns: JWT token and user profile.

- `POST /auth/login`
  - Body: `{ "email": "student@example.com", "password": "secret" }`
  - Returns: JWT token and user profile.

## Resume

- `POST /resumes`
  - Multipart field: `file`
  - Parses PDF text with Apache PDFBox, extracts known skills and education, stores resume and skills.

- `GET /resumes`
  - Lists uploaded resumes for the authenticated user.

## Interviews

- `POST /interviews/generate`
  - Body: `{ "roleName": "Java Developer", "difficulty": "FRESHER", "count": 8 }`
  - Generates AI/mock questions from latest resume skills.

- `GET /interviews`
  - Lists interview sessions.

- `POST /interviews/{interviewId}/submit`
  - Body: `{ "answers": { "1": "My answer text" } }`
  - Scores answers using keywords, answer length, grammar proxy, and relevance.

- `GET /interviews/{interviewId}/result`
  - Fetches score, feedback, strong areas, weak areas.

## Analytics and Recommendations

- `GET /analytics`
  - Returns total interviews, average score, skill performance, progress trend, weak areas, and recommendations.

- `POST /chat`
  - Body: `{ "message": "How should I improve Java?" }`
  - Returns chatbot coaching reply.

## Admin

Requires `ADMIN` role. The first registered user is automatically created as admin.

- `GET /admin/overview`
- `GET /admin/users`
