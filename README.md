# Sleepify Backend

A production-ready REST API for **Sleepify** — a mobile sleep schedule tracker and fixer app. Built with Java 21, Spring Boot 4.x, and MongoDB.

---

## Features

- JWT-based authentication (access + refresh tokens)
- User profile and sleep schedule management
- Sleep session logging with automatic duration and sleep debt calculation
- Aggregated sleep statistics, consistency scoring, and streak tracking
- Lo-fi playlist management
- Swagger UI for interactive API documentation

---

## Prerequisites

- Java 21+
- MongoDB 6+ (running locally or via URI)
- Maven 3.9+

---

## Environment Variables

| Variable    | Description                          | Default                              |
|-------------|--------------------------------------|--------------------------------------|
| `MONGO_URI` | MongoDB connection URI               | `mongodb://localhost:27017/sleepify` |
| `JWT_SECRET`| Secret key for signing JWT tokens    | *(required in production)*           |

---

## How to Run Locally

1. **Clone the repository**
   ```bash
   git clone <repo-url>
   cd Sleepify
   ```

2. **Set environment variables**
   ```bash
   export MONGO_URI=mongodb://localhost:27017/sleepify
   export JWT_SECRET=your-very-long-secret-key-at-least-32-chars
   ```

3. **Run the application**
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Access the API**
   - Base URL: `http://localhost:8080`
   - Swagger UI: `http://localhost:8080/swagger-ui.html`

---

## How to Run Tests

```bash
./mvnw test
```

---

## Swagger UI

Once the application is running, visit:

```
http://localhost:8080/swagger-ui.html
```

All endpoints are documented with request/response examples grouped by tag: `Auth`, `Users`, `Schedule`, `Sessions`, `Stats`, `Playlists`.
