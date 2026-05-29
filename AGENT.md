# AGENT.md — Sleepify Backend

## Project Overview

You are building the backend for **Sleepify**, a mobile sleep schedule tracker and fixer app. Your job is to implement a production-ready REST API using **Java 17+**, **Spring Boot 3.x**, and **MongoDB** (via Spring Data MongoDB). The app allows users to create accounts, set a target sleep time, lock their phone at that time with optional lo-fi music playback, and track their sleep quality over time.

---

## Tech Stack

| Layer | Technology                                     |
|---|------------------------------------------------|
| Language | Java 21+                                       |
| Framework | Spring Boot 3.x                                |
| Database | MongoDB (Spring Data MongoDB)                  |
| Auth | JWT (Access + Refresh tokens)                  |
| Build Tool | Maven or Gradle                                |
| Testing | JUnit 5 + Mockito                              |
| API Docs | Springdoc OpenAPI (Swagger UI)                 |
| Validation | Jakarta Bean Validation (`jakarta.validation`) |

---

## Architecture

Follow a clean layered architecture:

```
com.sleepify
├── config/           # Security, MongoDB, CORS, Swagger configs
├── controller/       # REST controllers (@RestController)
├── service/          # Business logic interfaces + implementations
├── repository/       # Spring Data MongoDB repositories
├── model/            # MongoDB document models (@Document)
├── dto/              # Request and Response DTOs (records or classes)
├── exception/        # Custom exceptions + global handler
├── security/         # JWT filter, UserDetailsService, token utils
└── SleepifyApplication.java
```

- Controllers only handle HTTP concerns (request/response mapping, validation triggers).
- Services contain all business logic.
- Repositories talk to MongoDB.
- DTOs are always used at the controller boundary — never expose documents directly.

---

## MongoDB Documents (Models)

### `users` collection

```java
@Document(collection = "users")
public class User {
    @Id
    private String id;

    @Indexed(unique = true)
    private String email;

    private String username;
    private String passwordHash;

    // Sleep schedule settings
    private String targetSleepTime;     // "HH:mm" format, e.g. "22:30"
    private String targetWakeTime;      // "HH:mm" format, e.g. "06:30"
    private boolean phoneLockEnabled;   // Lock phone at sleep time
    private boolean musicEnabled;       // Play lo-fi music at sleep time
    private String selectedPlaylistId;  // Reference to chosen lo-fi playlist

    // Account metadata
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### `sleep_sessions` collection

```java
@Document(collection = "sleep_sessions")
public class SleepSession {
    @Id
    private String id;

    private String userId;              // Reference to User

    private LocalDateTime scheduledSleepTime;
    private LocalDateTime actualSleepTime;      // When user actually slept (client-reported)
    private LocalDateTime actualWakeTime;        // When user actually woke (client-reported)

    private int sleepQualityScore;      // 1–10, client-reported or calculated
    private int durationMinutes;        // Calculated: wakeTime - sleepTime
    private long sleepDebtMinutes;      // Calculated: target duration - actual duration

    private boolean phoneLocked;        // Was phone lock triggered?
    private boolean musicPlayed;        // Did music play?

    private String notes;               // Optional user notes

    private LocalDateTime createdAt;
}
```

### `playlists` collection

```java
@Document(collection = "playlists")
public class Playlist {
    @Id
    private String id;

    private String name;            // e.g. "Rainy Night Lo-Fi"
    private String description;
    private String coverImageUrl;
    private List<Track> tracks;
    private boolean isDefault;      // Pre-loaded by admin
}
```

### `Track` (embedded in Playlist)

```java
public class Track {
    private String title;
    private String artist;
    private String audioUrl;        // Hosted audio file URL
    private int durationSeconds;
}
```

---

## REST API Endpoints

### Auth — `/api/v1/auth`

| Method | Path | Description | Auth Required |
|---|---|---|---|
| POST | `/register` | Create a new user account | No |
| POST | `/login` | Authenticate and receive JWT tokens | No |
| POST | `/refresh` | Refresh access token using refresh token | No |
| POST | `/logout` | Invalidate refresh token | Yes |

#### `POST /register` Request Body
```json
{
  "email": "user@example.com",
  "username": "sleeper99",
  "password": "StrongPass123!"
}
```

#### `POST /login` Request Body
```json
{
  "email": "user@example.com",
  "password": "StrongPass123!"
}
```

#### Auth Response
```json
{
  "accessToken": "<jwt>",
  "refreshToken": "<jwt>",
  "expiresIn": 900
}
```

---

### User Profile — `/api/v1/users`

| Method | Path | Description | Auth Required |
|---|---|---|---|
| GET | `/me` | Get current user's profile | Yes |
| PUT | `/me` | Update profile info | Yes |
| DELETE | `/me` | Delete account | Yes |

---

### Sleep Schedule — `/api/v1/schedule`

| Method | Path | Description | Auth Required |
|---|---|---|---|
| GET | `/` | Get current user's sleep schedule settings | Yes |
| PUT | `/` | Set or update sleep schedule | Yes |

#### `PUT /schedule` Request Body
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

### Sleep Sessions — `/api/v1/sessions`

| Method | Path | Description | Auth Required |
|---|---|---|---|
| POST | `/` | Log a completed sleep session | Yes |
| GET | `/` | Get paginated list of past sessions | Yes |
| GET | `/{id}` | Get a single session by ID | Yes |
| DELETE | `/{id}` | Delete a session | Yes |

#### `POST /sessions` Request Body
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

The service layer must:
- Calculate `durationMinutes` from `actualSleepTime` and `actualWakeTime`
- Calculate `sleepDebtMinutes` by comparing actual duration to target duration derived from the user's schedule settings
- Persist `scheduledSleepTime` from the user's `targetSleepTime` setting at the time of logging

---

### Sleep Stats — `/api/v1/stats`

| Method | Path | Description | Auth Required |
|---|---|---|---|
| GET | `/summary` | Aggregated stats for the current user | Yes |
| GET | `/streak` | Current and longest sleep streak | Yes |
| GET | `/weekly` | Last 7 days of session data | Yes |

#### `GET /stats/summary` Response
```json
{
  "totalSessions": 42,
  "averageSleepDurationMinutes": 437,
  "averageQualityScore": 7.4,
  "totalSleepDebtMinutes": 180,
  "bestSleepScore": 10,
  "worstSleepScore": 3,
  "consistencyScore": 82.5
}
```

**Consistency Score** = percentage of sessions where `actualSleepTime` was within 30 minutes of `targetSleepTime`.

#### `GET /stats/streak` Response
```json
{
  "currentStreak": 5,
  "longestStreak": 14
}
```

A streak increments each consecutive day the user logs a session with a quality score >= 5 and sleep time within 45 minutes of their target.

---

### Playlists — `/api/v1/playlists`

| Method | Path | Description | Auth Required |
|---|---|---|---|
| GET | `/` | List all available lo-fi playlists | Yes |
| GET | `/{id}` | Get playlist details with track list | Yes |

---

## Security Implementation

### JWT Configuration

- **Access token**: Short-lived (15 minutes), signed with HS256
- **Refresh token**: Long-lived (7 days), stored hashed in MongoDB on the user document
- Store the secret key in `application.properties` via environment variable: `JWT_SECRET`

### Spring Security Filter Chain

- `JwtAuthenticationFilter` extends `OncePerRequestFilter`
- Extract `Authorization: Bearer <token>` header
- Validate token, load `UserDetails`, set `SecurityContextHolder`
- Permit: `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`, `GET /api/v1/playlists/**`
- Require authentication: all other routes

### Password Hashing

- Use `BCryptPasswordEncoder` with strength 12

---

## Validation Rules

Apply Jakarta Bean Validation annotations on all request DTOs:

| Field | Rule |
|---|---|
| `email` | `@Email`, `@NotBlank` |
| `username` | `@NotBlank`, `@Size(min=3, max=30)` |
| `password` | `@NotBlank`, `@Size(min=8)`, must contain uppercase + digit |
| `targetSleepTime` | `@Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$")` |
| `targetWakeTime` | Same pattern as above |
| `sleepQualityScore` | `@Min(1)`, `@Max(10)` |
| `actualSleepTime` | `@NotNull`, must be in the past |
| `actualWakeTime` | `@NotNull`, must be after `actualSleepTime` |

---

## Exception Handling

Create a `@RestControllerAdvice` global exception handler. Return consistent error responses:

```json
{
  "timestamp": "2024-01-15T22:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "targetSleepTime must match HH:mm format",
  "path": "/api/v1/schedule"
}
```

Handle at minimum:
- `ResourceNotFoundException` → 404
- `DuplicateEmailException` → 409
- `InvalidCredentialsException` → 401
- `AccessDeniedException` → 403
- `MethodArgumentNotValidException` → 400 (with per-field errors)
- `JwtExpiredException` → 401

---

## Service Logic Details

### `SleepSessionService`

```
logSession(userId, request):
  1. Fetch user schedule settings
  2. Calculate durationMinutes = ChronoUnit.MINUTES.between(actualSleepTime, actualWakeTime)
  3. Calculate targetDuration = ChronoUnit.MINUTES.between(targetSleepTime, targetWakeTime)
     - Handle overnight wrap (e.g. 22:30 → 06:30 = 480 mins)
  4. Calculate sleepDebtMinutes = targetDuration - durationMinutes (can be negative if overslept)
  5. Set scheduledSleepTime from user's targetSleepTime resolved to same calendar date
  6. Save and return session DTO
```

### `StatsService`

```
getSummary(userId):
  - Aggregate over all sessions for userId
  - Calculate averages using Java streams
  - Consistency = sessions where |actualSleepTime - scheduledSleepTime| <= 30 mins / total sessions * 100

getStreak(userId):
  - Fetch all sessions ordered by date DESC
  - Walk backward counting consecutive qualifying days
  - A "qualifying" session: qualityScore >= 5 AND sleep offset <= 45 mins
```

---

## Application Configuration

### `application.properties`

```properties
spring.application.name=sleepify

# MongoDB
spring.data.mongodb.uri=${MONGO_URI:mongodb://localhost:27017/sleepify}

# JWT
app.jwt.secret=${JWT_SECRET}
app.jwt.access-token-expiry-ms=900000
app.jwt.refresh-token-expiry-ms=604800000

# Server
server.port=8080
server.servlet.context-path=/

# Swagger
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.enabled=true
```

---

## MongoDB Indexes

Define these indexes either via `@Indexed` annotations or a `MongoConfig` class on startup:

```
users:          email (unique)
sleep_sessions: userId + createdAt (compound, for time-range queries)
sleep_sessions: userId (for user-scoped queries)
playlists:      isDefault
```

---

## API Response Envelope

All successful responses follow this shape:

```json
{
  "success": true,
  "data": { ... },
  "message": "Operation completed successfully"
}
```

Wrap all controller responses in a generic `ApiResponse<T>` class:

```java
public record ApiResponse<T>(boolean success, T data, String message) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, "Success");
    }
    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<>(true, data, message);
    }
}
```

---

## Testing Requirements

Write unit tests for:
- All `Service` classes (mock repositories with Mockito)
- `JwtUtils` token generation and validation
- Sleep debt and duration calculation logic
- Streak calculation logic
- Global exception handler

Write integration tests for:
- Auth flow (register → login → access protected endpoint → refresh → logout)
- Full session logging and stats retrieval flow

Use `@SpringBootTest` with an embedded MongoDB (`de.flapdoodle.embed.mongo`) for integration tests.

---

## Documentation Requirements

After implementation, generate the following documentation:

### 1. `README.md`
- Project description and features
- Prerequisites (Java 17, MongoDB, Maven)
- Environment variables table (`MONGO_URI`, `JWT_SECRET`)
- How to run locally (step-by-step)
- How to run tests
- Link to Swagger UI

### 2. `API_REFERENCE.md`
- Full endpoint table with method, path, auth, description
- Request/response body examples for every endpoint
- Error codes and meanings

### 3. Swagger / OpenAPI
- Annotate every controller with `@Tag`, `@Operation`, `@ApiResponse`
- Annotate every DTO with `@Schema`
- Group endpoints by tag: `Auth`, `Users`, `Schedule`, `Sessions`, `Stats`, `Playlists`
- Expose at `/swagger-ui.html`

### 4. `DATA_MODEL.md`
- Entity relationship overview (described in text + table, no external tools)
- Field-by-field descriptions for each MongoDB document
- Indexes and their rationale

---

## Coding Standards

- Use `record` types for DTOs where immutability is appropriate
- Use `Optional<T>` returns from repositories; never return null
- All service methods must be annotated with `@Transactional` where multiple writes occur (note: MongoDB single-document ops are atomic; use transactions for multi-document writes only if a replica set is available)
- Log meaningful messages at `INFO` for business events and `ERROR` for exceptions using SLF4J
- Never log passwords, tokens, or PII
- Every public service method must have a Javadoc comment describing purpose, params, and return value

---

## Out of Scope (Mobile / Client Concerns)

The following are handled by the mobile client — the backend only stores and serves data:

- Actual phone lock enforcement (OS-level, handled by mobile app)
- Lo-fi music playback (streamed from URLs provided by the API)
- Push notifications for sleep time reminders
- Biometric or sensor-based sleep detection

The backend provides the schedule data and session logging endpoints. The mobile app is responsible for triggering lock/music at the right time and reporting back the session result.

---

## Deliverables Checklist

- [ ] Spring Boot project scaffolded with all dependencies in `pom.xml` / `build.gradle`
- [ ] All MongoDB document models created
- [ ] All DTOs (request + response) created with validation annotations
- [ ] JWT security filter chain configured
- [ ] All REST controllers implemented
- [ ] All service classes implemented with business logic
- [ ] Global exception handler implemented
- [ ] MongoDB indexes configured
- [ ] `ApiResponse<T>` wrapper applied to all endpoints
- [ ] Unit tests written for all services
- [ ] Integration tests written for auth and session flows
- [ ] Swagger annotations applied to all controllers and DTOs
- [ ] `README.md` written
- [ ] `API_REFERENCE.md` written
- [ ] `DATA_MODEL.md` written
