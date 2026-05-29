# API Reference

Base URL: `http://localhost:8080`

All successful responses are wrapped in:
```json
{
  "success": true,
  "data": { ... },
  "message": "Operation completed successfully"
}
```

---

## Auth — `/api/v1/auth`

| Method | Path       | Auth Required | Description                          |
|--------|------------|---------------|--------------------------------------|
| POST   | `/register`| No            | Create a new user account            |
| POST   | `/login`   | No            | Authenticate and receive JWT tokens  |
| POST   | `/refresh` | No            | Refresh access token                 |
| POST   | `/logout`  | Yes           | Invalidate refresh token             |

### POST `/api/v1/auth/register`
**Request:**
```json
{
  "username": "sleeper99",
  "email": "user@example.com",
  "password": "StrongPass123!"
}
```
**Response (201):**
```json
{
  "success": true,
  "data": {
    "accessToken": "<jwt>",
    "refreshToken": "<jwt>",
    "expiresIn": 900
  },
  "message": "User registered successfully"
}
```

### POST `/api/v1/auth/login`
**Request:**
```json
{
  "email": "user@example.com",
  "password": "StrongPass123!"
}
```
**Response (200):** Same shape as register response.

### POST `/api/v1/auth/refresh`
**Request:**
```json
{ "refreshToken": "<jwt>" }
```
**Response (200):** New access + refresh tokens.

### POST `/api/v1/auth/logout`
**Headers:** `Authorization: Bearer <accessToken>`
**Response (200):**
```json
{ "success": true, "data": null, "message": "Logged out successfully" }
```

---

## Users — `/api/v1/users`

| Method | Path  | Auth Required | Description                  |
|--------|-------|---------------|------------------------------|
| GET    | `/me` | Yes           | Get current user's profile   |
| PUT    | `/me` | Yes           | Update profile info          |
| DELETE | `/me` | Yes           | Delete account               |

### GET `/api/v1/users/me`
**Response (200):**
```json
{
  "success": true,
  "data": {
    "id": "abc123",
    "email": "user@example.com",
    "username": "sleeper99",
    "targetSleepTime": "22:30",
    "targetWakeTime": "06:30",
    "phoneLockEnabled": true,
    "musicEnabled": true,
    "selectedPlaylistId": "playlist1",
    "createdAt": "2024-01-15T10:00:00"
  },
  "message": "Success"
}
```

### PUT `/api/v1/users/me`
**Request:**
```json
{ "username": "newsleeper" }
```

---

## Schedule — `/api/v1/schedule`

| Method | Path | Auth Required | Description                          |
|--------|------|---------------|--------------------------------------|
| GET    | `/`  | Yes           | Get current user's sleep schedule    |
| PUT    | `/`  | Yes           | Set or update sleep schedule         |

### PUT `/api/v1/schedule`
**Request:**
```json
{
  "targetSleepTime": "22:30",
  "targetWakeTime": "06:30",
  "phoneLockEnabled": true,
  "musicEnabled": true,
  "selectedPlaylistId": "abc123"
}
```

---

## Sessions — `/api/v1/sessions`

| Method | Path     | Auth Required | Description                        |
|--------|----------|---------------|------------------------------------|
| POST   | `/`      | Yes           | Log a completed sleep session      |
| GET    | `/`      | Yes           | Get paginated list of sessions     |
| GET    | `/{id}`  | Yes           | Get a single session by ID         |
| DELETE | `/{id}`  | Yes           | Delete a session                   |

### POST `/api/v1/sessions`
**Request:**
```json
{
  "actualSleepTime": "2024-01-15T23:10:00",
  "actualWakeTime": "2024-01-16T06:45:00",
  "sleepQualityScore": 8,
  "phoneLocked": true,
  "musicPlayed": true,
  "notes": "Fell asleep faster than usual"
}
```
**Response (201):**
```json
{
  "success": true,
  "data": {
    "id": "session1",
    "userId": "user1",
    "scheduledSleepTime": "2024-01-15T22:30:00",
    "actualSleepTime": "2024-01-15T23:10:00",
    "actualWakeTime": "2024-01-16T06:45:00",
    "sleepQualityScore": 8,
    "durationMinutes": 455,
    "sleepDebtMinutes": 25,
    "phoneLocked": true,
    "musicPlayed": true,
    "notes": "Fell asleep faster than usual",
    "createdAt": "2024-01-16T07:00:00"
  },
  "message": "Session logged successfully"
}
```

---

## Stats — `/api/v1/stats`

| Method | Path        | Auth Required | Description                          |
|--------|-------------|---------------|--------------------------------------|
| GET    | `/summary`  | Yes           | Aggregated stats for current user    |
| GET    | `/streak`   | Yes           | Current and longest sleep streak     |
| GET    | `/weekly`   | Yes           | Last 7 days of session data          |

### GET `/api/v1/stats/summary`
**Response (200):**
```json
{
  "success": true,
  "data": {
    "totalSessions": 42,
    "averageSleepDurationMinutes": 437.0,
    "averageQualityScore": 7.4,
    "totalSleepDebtMinutes": 180,
    "bestSleepScore": 10,
    "worstSleepScore": 3,
    "consistencyScore": 82.5
  },
  "message": "Success"
}
```

### GET `/api/v1/stats/streak`
**Response (200):**
```json
{
  "success": true,
  "data": { "currentStreak": 5, "longestStreak": 14 },
  "message": "Success"
}
```

---

## Playlists — `/api/v1/playlists`

| Method | Path     | Auth Required | Description                          |
|--------|----------|---------------|--------------------------------------|
| GET    | `/`      | Yes           | List all available lo-fi playlists   |
| GET    | `/{id}`  | Yes           | Get playlist details with track list |

### GET `/api/v1/playlists/{id}`
**Response (200):**
```json
{
  "success": true,
  "data": {
    "id": "playlist1",
    "name": "Rainy Night Lo-Fi",
    "description": "Chill beats for deep sleep",
    "coverImageUrl": "https://example.com/cover.jpg",
    "tracks": [
      {
        "title": "Midnight Rain",
        "artist": "Lo-Fi Artist",
        "audioUrl": "https://example.com/track1.mp3",
        "durationSeconds": 180
      }
    ],
    "isDefault": true
  },
  "message": "Success"
}
```

---

## Error Responses

All errors follow this shape:
```json
{
  "timestamp": "2024-01-15T22:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "targetSleepTime must match HH:mm format",
  "path": "/api/v1/schedule"
}
```

| HTTP Status | Meaning                        | Trigger                          |
|-------------|--------------------------------|----------------------------------|
| 400         | Bad Request                    | Validation failure               |
| 401         | Unauthorized                   | Invalid credentials / expired JWT|
| 403         | Forbidden                      | Access denied                    |
| 404         | Not Found                      | Resource not found               |
| 409         | Conflict                       | Duplicate email on registration  |
| 500         | Internal Server Error          | Unexpected server error          |
