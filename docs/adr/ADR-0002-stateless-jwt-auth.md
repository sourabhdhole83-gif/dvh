# ADR-0002: Stateless JWT authentication with refresh tokens

Status: Accepted | Date: 2026-11-28

## Context
The API will serve a React frontend and possibly a mobile app. Server-side sessions would need shared session storage when the app runs on more than one instance.

## Decision
- Login returns a short-lived JWT access token and a longer-lived refresh token.
- A `JwtAuthenticationFilter` validates the `Authorization: Bearer` header and sets the Spring Security context.
- Refresh tokens are stored in the database so logout and revocation work.
- Authorization uses roles (ADMIN, CUSTOMER, VENDOR) with `@PreAuthorize`.
- Passwords are stored with BCrypt. The JWT secret comes from an environment variable.

## Consequences
- Positive: any instance can serve any request; no session store.
- Negative: an access token cannot be revoked before it expires, so its lifetime must stay short.
- Follow-ups: rate limit login; return the same error for wrong email and wrong password.
