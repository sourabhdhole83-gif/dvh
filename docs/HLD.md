# DVH High-Level Design

Status: Draft | Owner: Sourabh Dhole | Last updated: 2026-11-28

## 1. Context and goals

DVH lets customers rent vehicles by the hour and lets vendors earn from idle vehicles.

Goals:
- Customers search, book (minimum 12 hours) and pay online.
- Vendors list vehicles and see their bookings.
- Admins approve vendors and KYC documents.
- No vehicle is ever double-booked.

Non-goals (for MVP): mobile app, coupons, refunds, vendor payouts, live GPS tracking (planned later).

## 2. Architecture

One Spring Boot application (monolith) with one MySQL database.

```
Clients (React planned, Swagger, Postman)
        |  HTTPS + JWT
        v
Spring Boot monolith
  Security filter chain (JWT)
  Controllers  (REST, DTOs)
  Services     (business rules, transactions)
  Repositories (Spring Data JPA)
        |                |                 |
        v                v                 v
      MySQL        MinIO / S3      Payment gateway, Email
```

Every module (User, Vendor, Vehicle, KYC, Booking, Payment, Availability, Notification, Admin) uses the same internal template: Entity, Repository, DTO, Mapper, Service, ServiceImpl, Controller.

## 3. Key flows

### Booking
1. Customer picks vehicle and dates.
2. System checks KYC is approved; otherwise rejects.
3. In one transaction: lock the vehicle row, check no overlapping booking, create booking as PENDING.
4. Payment succeeds (verified webhook) -> booking CONFIRMED, vendor notified.
5. Unpaid PENDING bookings expire after a time limit and release the slot.

See [ADR-0003](adr/ADR-0003-pessimistic-locking-for-bookings.md).

### Authentication
Login returns a short-lived access token and a longer-lived refresh token. A filter validates the bearer token on each request. See [ADR-0002](adr/ADR-0002-stateless-jwt-auth.md).

## 4. Data

Core tables: users, vendors, vehicles, vehicle_images, kyc_documents, bookings, payments, availability_blocks, notifications.

- Unique: users.email, vehicles.registration_no.
- Index: bookings (vehicle_id, start_time, end_time).
- Money as DECIMAL; times stored in UTC.
- Schema changes through Flyway only.
- Files (KYC documents, images) live in object storage; the database stores only the object key.

## 5. Non-functional requirements

| Area | Decision |
| --- | --- |
| Consistency | Bookings use pessimistic locking inside a transaction |
| Security | BCrypt passwords, JWT, role checks, secrets from environment variables |
| Performance | Pagination everywhere, indexes, avoid N+1, cache only after measuring |
| Background work | Email and booking expiry run off the request thread |
| Observability | Structured logs with request id, Actuator health endpoint |

## 6. Deployment

Docker image built in CI from `master`. Configuration through environment variables and Spring profiles. Flyway migrates the schema on startup. Rollback by redeploying the previous image tag; migrations must stay backward compatible.

## 7. Risks and open questions

- Payment provider not chosen yet.
- GPS hardware or provider for tracking is undecided.
- Hosting target (VPS vs cloud) depends on budget.

## 8. Future evolution

Split out Notification, Payment and Tracking into services only if load or team size requires it. Not needed while the system is a monolith (no API gateway yet).
