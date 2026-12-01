# CalmWeek — Backend API Specification & Contract

This document provides the complete REST API specification, request/response JSON contracts, headers, and error handling specifications for the **CalmWeek** backend service.

---

## 📌 General Conventions

### Base URL
`https://api.calmweek.example.com/`

### Headers
All authenticated API requests must include the JWT bearer token in the `Authorization` header:

```http
Content-Type: application/json
Authorization: Bearer <JWT_ACCESS_TOKEN>
```

### Date and Time Formats
- Timestamps: ISO-8601 UTC string (e.g. `2026-11-23T12:34:56Z`)
- Local Dates: `YYYY-MM-DD` (e.g. `2026-11-24`)
- Local Times: `HH:mm` in 24-hour format (e.g. `09:30`, `14:15`)

---

## 🔐 1. Authentication Endpoints

### 1.1 User Registration
- **Endpoint:** `POST /api/v1/auth/register`
- **Authentication:** None

#### Request Payload
```json
{
  "fullName": "Alex Smith",
  "email": "alex.smith@university.edu",
  "password": "SecurePassword123!"
}
```

#### Response Payload (`201 Created`)
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c3JfOTg3NjU0MzIxIiwiaWF0IjoxNTE2MjM5MDIyfQ...",
  "user": {
    "id": "usr_987654321",
    "fullName": "Alex Smith",
    "email": "alex.smith@university.edu",
    "createdAt": "2026-11-23T12:00:00Z"
  }
}
```

---

### 1.2 User Login
- **Endpoint:** `POST /api/v1/auth/login`
- **Authentication:** None

#### Request Payload
```json
{
  "email": "alex.smith@university.edu",
  "password": "SecurePassword123!"
}
```

#### Response Payload (`200 OK`)
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": "usr_987654321",
    "fullName": "Alex Smith",
    "email": "alex.smith@university.edu",
    "createdAt": "2026-11-23T12:00:00Z"
  }
}
```

---

### 1.3 Request Password Reset
- **Endpoint:** `POST /api/v1/auth/reset-password`
- **Authentication:** None

#### Request Payload
```json
{
  "email": "alex.smith@university.edu"
}
```

#### Response Payload (`200 OK`)
```json
{
  "message": "Password reset instructions sent to your email.",
  "success": true
}
```

---

## 🤖 2. AI Wellness Assistant Endpoints

### 2.1 Create Conversation
- **Endpoint:** `POST /api/v1/ai/conversations`
- **Authentication:** Bearer Token

#### Request Payload
```json
{
  "title": "Exam Stress Support"
}
```

#### Response Payload (`201 Created`)
```json
{
  "id": "conv_123456789",
  "userId": "usr_987654321",
  "title": "Exam Stress Support",
  "createdAt": "2026-11-23T12:30:00Z",
  "updatedAt": "2026-11-23T12:30:00Z"
}
```

---

### 2.2 List Conversations
- **Endpoint:** `GET /api/v1/ai/conversations`
- **Authentication:** Bearer Token

#### Response Payload (`200 OK`)
```json
[
  {
    "id": "conv_123456789",
    "userId": "usr_987654321",
    "title": "Exam Stress Support",
    "createdAt": "2026-11-23T12:30:00Z",
    "updatedAt": "2026-11-23T12:35:00Z"
  }
]
```

---

### 2.3 Get Messages for Conversation
- **Endpoint:** `GET /api/v1/ai/conversations/{conversationId}/messages`
- **Authentication:** Bearer Token

#### Response Payload (`200 OK`)
```json
[
  {
    "id": "msg_001",
    "conversationId": "conv_123456789",
    "userId": "usr_987654321",
    "role": "user",
    "content": "I am feeling overwhelmed with exam preparation.",
    "createdAt": "2026-11-23T12:31:00Z"
  },
  {
    "id": "msg_002",
    "conversationId": "conv_123456789",
    "userId": "usr_987654321",
    "role": "assistant",
    "content": "I understand exam pressure can feel heavy. Let's break things down into smaller, manageable steps together.",
    "createdAt": "2026-11-23T12:31:05Z"
  }
]
```

---

### 2.4 Send Message
- **Endpoint:** `POST /api/v1/ai/conversations/{conversationId}/messages`
- **Authentication:** Bearer Token

#### Request Payload
```json
{
  "content": "I'm feeling stressed about my upcoming exams.",
  "context": {
    "includeMoodSummary": true,
    "includeAssessmentSummary": true,
    "includeStudySummary": true
  }
}
```

#### Response Payload (`200 OK`)
```json
{
  "conversationId": "conv_123456789",
  "message": {
    "id": "msg_003",
    "conversationId": "conv_123456789",
    "userId": "usr_987654321",
    "role": "assistant",
    "content": "I see you have 3 study tasks planned for today. Taking a short 10-minute break between sessions can help reduce tension.",
    "createdAt": "2026-11-23T12:32:00Z"
  }
}
```

---

### 2.5 Delete Conversation
- **Endpoint:** `DELETE /api/v1/ai/conversations/{conversationId}`
- **Authentication:** Bearer Token

#### Response Payload (`200 OK`)
```json
{
  "success": true,
  "message": "Conversation deleted successfully."
}
```

---

## 📅 3. AI-Assisted Study Planning Endpoints

### 3.1 Generate Structured Study Plan
- **Endpoint:** `POST /api/v1/ai/study-plans/generate`
- **Authentication:** Bearer Token

#### Request Payload (`GeneratePlanRequest`)
```json
{
  "studentRequirements": "I have Java on Nov 27 and DBMS on Nov 29. I can study 5 hours daily.",
  "existingSubjects": [
    { "id": "subj_001", "name": "Java Programming" },
    { "id": "subj_002", "name": "Database Management Systems" }
  ],
  "availabilityContext": "5 hours daily"
}
```

#### Response Payload (`GeneratePlanResponse` - `200 OK`)
```json
{
  "planId": "plan_987654321",
  "title": "Personalized Exam Preparation Plan",
  "summary": "A proposed timetable tailored to your upcoming examinations and available study hours.",
  "status": "DRAFT",
  "sessions": [
    {
      "temporaryId": "sess_001",
      "subjectId": "subj_002",
      "title": "DBMS Concept Revision",
      "description": "Revise normalization and transactions",
      "date": "2026-11-24",
      "startTime": "09:00",
      "endTime": "10:30",
      "durationMinutes": 90,
      "sessionType": "FOCUS",
      "priority": "HIGH"
    },
    {
      "temporaryId": "sess_002",
      "subjectId": "subj_001",
      "title": "Java Practice Questions",
      "description": "Practice Stream API and Multithreading",
      "date": "2026-11-24",
      "startTime": "10:45",
      "endTime": "11:45",
      "durationMinutes": 60,
      "sessionType": "FOCUS",
      "priority": "MEDIUM"
    }
  ]
}
```

---

## 🚨 4. Standard Error Response Specification

All error responses from the server must return appropriate HTTP status codes and adhere to this structure:

```json
{
  "status": 400,
  "code": "BAD_REQUEST",
  "message": "Detailed description of the validation or business logic error.",
  "timestamp": "2026-11-23T12:00:00Z"
}
```

### Standard Status Codes
- `400 Bad Request`: Validation failure or missing required fields.
- `401 Unauthorized`: Missing or expired Bearer token.
- `403 Forbidden`: User does not own the requested resource.
- `404 Not Found`: Resource does not exist.
- `429 Too Many Requests`: Exceeded AI Gateway rate limit.
- `500 Internal Server Error`: Backend or LLM Provider error.
