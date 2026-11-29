# LLD: User, Vendor and Auth modules

Status: User and Vendor entities, repositories, DTOs, mappers and the JWT filter exist. Refresh token, logout and RBAC are in Phase 1.

## Responsibilities

| Class | Responsibility |
| --- | --- |
| `User` | Table `users`: email (unique, lowercase), BCrypt password, `Role`, `UserStatus` |
| `Vendor` | Table `vendors`: one profile per VENDOR user, `approval_status` |
| `UserService` | Register, read and update own profile |
| `AuthService` | Login, refresh, logout |
| `JwtService` | Create and validate tokens |
| `JwtAuthenticationFilter` | Reads bearer token, sets security context |
| `RefreshToken` entity | Stored refresh tokens so they can be revoked |

## Use cases

1. **Register:** validate DTO, lowercase email, reject duplicates (409), hash password, default role CUSTOMER, status ACTIVE.
2. **Login:** authenticate, reject non-ACTIVE users, return access and refresh tokens.
3. **Refresh:** check the refresh token exists, is not revoked and not expired; issue a new access token (rotate the refresh token).
4. **Logout:** mark the refresh token revoked.
5. **Become vendor:** create vendor profile with `approval_status = PENDING`; admin approves later.

## Rules

- Same error message for wrong email and wrong password.
- Passwords never appear in a DTO or a log.
- A user cannot change their own role.
- Blocked or inactive users cannot log in or refresh.

## Tests to write

- Register with duplicate email returns 409.
- Login with wrong password returns 401.
- Expired or revoked refresh token is rejected.
- A CUSTOMER calling a VENDOR endpoint gets 403.
