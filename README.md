# Spring Boot Authentication & Authorization API

A REST API built with **Spring Boot 4** and **Spring Security 7**, implementing stateless JWT authentication with refresh tokens and role-based authorization (RBAC).

Built as a learning project to understand the internals of Spring Security — filters, `UserDetailsService`, JWT validation, method-level authorization, and centralized exception handling.

## Features

* User signup & login with BCrypt password hashing
* Stateless JWT access tokens + persisted refresh tokens
* Custom `OncePerRequestFilter` for JWT validation
* Role-based authorization with `@PreAuthorize` (`USER` / `ADMIN`)
* A seeded first admin account, with admin-only endpoints to promote other users
* Centralized exception handling (`@RestControllerAdvice`) returning clean, consistent JSON error responses
* Interactive API docs via Swagger UI
* Layered architecture: Controller → Service → Repository, with DTOs and MapStruct for entity/DTO mapping

## Tech Stack

* Java 25, Spring Boot 4.1, Spring Security 7
* Spring Data JPA + MySQL
* JJWT for JSON Web Tokens
* springdoc-openapi (Swagger UI)
* MapStruct + Lombok
* Maven

## Getting Started

### Prerequisites

* Java 25+
* Maven
* MySQL

### Environment Variables

This project reads all secrets from environment variables — nothing is hardcoded. Set the following before running:

| Variable | Description |
|---|---|
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `JWT_SECRET_KEY` | Secret key used to sign JWTs (use a long, random string) |
| `ADMIN_USERNAME` | Username for the auto-seeded first admin account |
| `ADMIN_PASSWORD` | Password for the seeded admin |
| `ADMIN_EMAIL` | Email for the seeded admin |

### Run

```bash
mvn clean install
mvn spring-boot:run
```

On first startup, the app automatically creates one admin account using the `ADMIN_*` environment variables above (see `AdminSeeder`). Every admin after that must be promoted by an existing admin — see below.

### API Documentation (Swagger UI)

Once running, interactive API docs are available at:

```
http://localhost:8080/swagger-ui.html
```

The raw OpenAPI spec (JSON) is at `http://localhost:8080/v3/api-docs`.

To call protected endpoints from Swagger UI: log in via `/auth/login` to get an access token, click **Authorize** at the top of the page, and paste the token (no need to type `Bearer ` — Swagger adds that automatically).

## API Reference

### Auth (public — no token required)

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/signup` | Register a new user (always created with `ROLE_USER`) |
| POST | `/auth/login` | Log in, returns access + refresh tokens |
| POST | `/auth/refresh` | Exchange a refresh token for a new access token |

### User (requires authentication)

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/users/me` | Get the current user's profile |
| PUT | `/api/users/me` | Update the current user's profile |
| DELETE | `/api/users/me` | Delete the current user's account |

### Admin (requires `ROLE_ADMIN`)

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/admin/users/{userId}/promote` | Grant `ROLE_ADMIN` to another user |

## Security Notes

* Passwords are hashed with BCrypt and never stored or logged in plaintext.
* New users can never self-assign a role — every signup is hardcoded to `ROLE_USER` server-side, closing off a privilege-escalation path.
* The first admin is bootstrapped once at startup; every subsequent admin must be explicitly promoted by an existing one via the protected `/api/admin` endpoint.
