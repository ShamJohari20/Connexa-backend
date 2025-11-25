# 💬 Connexa — RealTime Chat Application

A production-ready, full-stack, real-time one-to-one chat application built with a **Spring Boot (Java)** backend and a **React (Vite)** frontend.  
Connexa demonstrates user registration/login, REST APIs for users and messages, persistent chat history (MySQL), and real-time messaging via WebSocket + STOMP.

---

## 📑 Table of Contents

- [Project Overview](#project-overview)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Repository Structure](#repository-structure)
- [Prerequisites](#prerequisites)
- [Environment Configuration](#environment-configuration)
- [Backend — Run Locally](#backend--run-locally)
- [Frontend — Run Locally](#frontend--run-locally)
- [Database Setup](#database-setup)
- [API Documentation (Swagger)](#api-documentation-swagger)
- [REST API — Quick Reference](#rest-api--quick-reference)
- [WebSocket (Real-time) — Quick Reference](#websocket-real-time--quick-reference)
- [Postman / Manual Testing](#postman--manual-testing)
- [Production & Deployment Notes](#production--deployment-notes)
- [Troubleshooting](#troubleshooting)
- [Coding & Design Decisions](#coding--design-decisions)

---

## 🧾 Project Overview

Connexa is a secure, modular chat application that follows best practices: layered backend (Controller → Service → Repository), JPA-based persistence, JWT stateless authentication, and a WebSocket + STOMP real-time layer. The React frontend consumes the REST APIs and subscribes to user-specific message queues for instant delivery and conversation updates.

---

## 🛠 Tech Stack

Backend
- Java 17+, Spring Boot 3.x
- Spring Security, Spring Data JPA, Spring WebSocket (STOMP)
- MySQL 8+ (or compatible)
- Maven, Lombok, Logback, SpringDoc OpenAPI (Swagger)

Frontend
- React (Vite)
- Axios, SockJS, @stomp/stompjs
- CSS Modules / your preferred styling
- React Router

---

## 🏗 Architecture

- REST APIs: handle auth, user listing, and chat history retrieval.
- JWT: stateless authentication — tokens issued at login and validated by a security filter.
- WebSocket + STOMP: real-time messaging via `/ws` endpoint, `/app/*` for application destinations, and `/user/{id}/queue/messages` for user-specific delivery.
- MySQL: persists users and messages for durable history.
- Layered design: Controller → Service → Repository → Entities/DTOs.

---

## 📁 Repository Structure

Adjust if needed to your actual layout.

```
/backend
  ├── src/main/java/com/connexa
  │     ├── config
  │     ├── controller
  │     ├── dto
  │     ├── entity
  │     ├── repository
  │     ├── security
  │     ├── service
  │     └── ConnexaApplication.java
  ├── src/main/resources
  │     └── application.properties
  └── pom.xml

/frontend
  ├── src
  │   ├── pages
  │   ├── components
  │   ├── services
  │   │    └── api.js
  │   └── main.jsx
  ├── package.json
  └── vite.config.js
```

---

## ✅ Prerequisites

- Java 17+ and Maven (backend)
- Node 16+ and npm/yarn (frontend)
- MySQL 8+ (or compatible RDBMS)
- Git

---

## ⚙ Environment Configuration

Backend example (application.properties or environment-based equivalents):

```properties
spring.application.name=Connexa
server.port=2025

# MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/connexa?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# JWT (replace with secure random string >= 32 chars)
jwt.secret=REPLACE_WITH_A_LONG_RANDOM_SECRET_MIN_32_CHARS
jwt.expiration=86400000

# CORS / Frontend origin
app.frontend.url=http://localhost:3000
```

Important: Use environment variables or a secrets store for production. jwt.secret should be at least 32 characters for HS256.

Frontend Axios setup (src/services/api.js):

```javascript
import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:2025"
});

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem("token");
    if (token) {
      config.headers["Authorization"] = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

api.interceptors.response.use(
  (res) => res,
  (error) => {
    if (error.response && error.response.status === 401) {
      localStorage.clear();
      window.location.href = "/login";
    }
    return Promise.reject(error);
  }
);

export default api;
```

---

## 🧮 Backend — Run Locally

1. Clone repo and enter backend:

```bash
git clone <repo-url>
cd backend
```

2. Configure `src/main/resources/application.properties` or set environment variables.

3. Start MySQL and create database:

```sql
CREATE DATABASE connexa;
```

4. Build and run:

```bash
mvn clean package
mvn spring-boot:run
# or
java -jar target/connexa.jar
```

App will be available at http://localhost:2025.

---

## 🖥 Frontend — Run Locally

1. Enter frontend and install deps:

```bash
cd frontend
npm install
# or
yarn
```

2. Ensure these libs are installed (if not already):

```bash
npm install axios sockjs-client @stomp/stompjs
```

3. Vite + SockJS shim (if you encounter "global is not defined")

- Option A: src/shims.js

```javascript
window.global = window;
```

Import `./shims` in `main.jsx`.

- Option B: vite.config.js

```javascript
import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

export default defineConfig({
  plugins: [react()],
  define: { global: "window" },
  resolve: {
    alias: {
      process: "process/browser",
      util: "util"
    }
  },
  optimizeDeps: {
    include: ["sockjs-client", "@stomp/stompjs"]
  }
});
```

And install polyfills:

```bash
npm install process util
```

4. Start dev server:

```bash
npm run dev
```

Frontend runs at http://localhost:3000 (default).

---

## 🗄 Database Setup

Suggested schema (JPA entities will generate this with `ddl-auto=update`):

users
- id (PK, bigint, auto)
- name (varchar)
- email (varchar, unique)
- password (varchar, BCrypt hashed)

messages
- id (PK, bigint, auto)
- sender_id (FK → users.id)
- receiver_id (FK → users.id)
- text (text)
- timestamp (datetime/timestamp)

Indexes: sender_id, receiver_id, timestamp.

---

## 📘 API Documentation (Swagger)

SpringDoc OpenAPI (Swagger UI) is available at:

```
http://localhost:2025/swagger-ui/index.html
```

If you get HTTP 403 for these endpoints, ensure they are permitted in your Spring Security config:

```java
.requestMatchers(
  "/v3/api-docs/**",
  "/swagger-ui/**",
  "/swagger-ui.html",
  "/swagger-resources/**",
  "/webjars/**",
  "/auth/**",
  "/ws/**"
).permitAll()
```

Add an OpenAPI security scheme for bearerAuth to enable the "Authorize" button.

---

## 🌐 REST API — Quick Reference

Auth
- POST /auth/signup
  Request:
  ```json
  {
    "name": "Sham",
    "email": "sham@example.com",
    "password": "StrongPass@123"
  }
  ```
  Returns created user DTO (no raw password).

- POST /auth/login
  Request:
  ```json
  {
    "email": "sham@example.com",
    "password": "StrongPass@123"
  }
  ```
  Example response:
  ```json
  {
    "token": "<jwt>",
    "id": 1,
    "name": "Sham",
    "email": "sham@example.com"
  }
  ```

Users
- GET /users/all — list users (protected)

Messages
- GET /chat/messages?u1=<id>&u2=<id> — chat history between two users (protected)
- POST /chat/send — optional REST send endpoint (real-time primarily uses WebSocket)

Protected endpoints require header:
```
Authorization: Bearer <token>
```

---

## 🔔 WebSocket (Real-time) — Quick Reference

- WebSocket endpoint: ws://localhost:2025/ws
- Application destination prefix: /app
- User destination: /user/{userId}/queue/messages

Frontend subscribe example (STOMP):

```javascript
stompClient.subscribe(`/user/${myUserId}/queue/messages`, (msg) => {
  const body = JSON.parse(msg.body);
  // update UI
});
```

Frontend send example:

```javascript
stompClient.publish({
  destination: "/app/send",
  body: JSON.stringify({
    senderId: 1,
    receiverId: 2,
    text: "Hello"
  })
});
```

Authentication: pass JWT token on WebSocket connect (e.g., as header or query param) and validate via HandshakeInterceptor or ChannelInterceptor to set Principal.

---

## 🧪 Postman / Manual Testing

Signup
- POST http://localhost:2025/auth/signup

Login
- POST http://localhost:2025/auth/login
- Save `token` from response and set Authorization header for other requests.

Postman Tests tab snippet (to store token & userId):

```javascript
if (pm.response.code === 200) {
  const json = pm.response.json();
  pm.environment.set("token", json.token);
  pm.environment.set("userId", json.id);
}
```

Then add header:
```
Authorization: Bearer {{token}}
```

Authorize in Swagger: click "Authorize" and enter `Bearer <token>`.

---

## 🚀 Production & Deployment Notes

Backend
- Build: `mvn clean package`
- Run: `java -jar target/connexa.jar`
- Use environment variables for configuration in prod (DB, JWT secret, CORS origins)

Frontend
- Build static assets: `npm run build`
- Serve `dist/` with nginx or any static server

Reverse proxy (nginx) snippet for APIs + WebSocket:

```nginx
location /api/ {
    proxy_pass http://backend:2025/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
}

location /ws {
    proxy_pass http://backend:2025/ws;
    proxy_http_version 1.1;
    proxy_set_header Upgrade $http_upgrade;
    proxy_set_header Connection "upgrade";
}
```

Scaling WebSocket: use STOMP broker relay (RabbitMQ / ActiveMQ) for multiple instances.

Security hardening: HTTPS, secure cookies, secrets in vault, short-lived access tokens + refresh tokens.

---

## 🩺 Troubleshooting

- 403 on Swagger: allow Swagger endpoints in security config.
- JWT key too short: use a ≥32 character secret.
- Postman `pm.response` undefined: put script in Tests tab.
- Vite + SockJS `global is not defined`: use shim or config fix.
- 401 from frontend: ensure token is saved and included in requests, and not expired.
- WebSocket auth failing: validate token in handshake interceptor and set the Principal.

---

## 🧠 Coding & Design Decisions

- Layered architecture for separation of concerns and easier testing.
- Spring Data JPA to reduce boilerplate and manage transactions.
- Stateless JWT auth for horizontal scaling.
- REST for CRUD/history and WebSocket for real-time messaging.
- Swagger / OpenAPI for discoverability and interactive testing.

---

Thank you for checking out Connexa — build useful things, and happy coding! 🎉