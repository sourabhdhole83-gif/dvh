# DVH - Dhole Vehicle Hub

Self-drive vehicle (car and bike) rental platform. Customers book by the hour (minimum 12 hours), vendors list and manage vehicles, admins approve vendors and KYC.

Customer-facing brand: "DVH - Car Rentals".

## Tech stack

Java 21, Spring Boot, Spring MVC, Spring Data JPA (Hibernate), MySQL, Flyway, MapStruct, Jakarta Validation, Spring Security with JWT, MinIO (S3 later), Swagger (OpenAPI), JUnit 5 and Mockito.

## Architecture in one line

Layered Spring Boot monolith (Controller, Service, Repository) with one module per business area. See [docs/HLD.md](docs/HLD.md) and [docs/adr](docs/adr).

## Modules

User, Vendor, Vehicle, KYC, Booking, Payment, Availability, Notification, Admin.

## Run locally

Prerequisites: JDK 21, Docker.

```bash
# 1. Start MySQL (and MinIO) from docker-compose
docker compose up -d

# 2. Set required environment variables
export DB_URL=jdbc:mysql://localhost:3306/dvh
export DB_USER=root
export DB_PASSWORD=<your-password>
export JWT_SECRET=<long-random-string>

# 3. Run the app with the dev profile (Flyway creates the schema on start)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Swagger UI (dev profile only): `http://localhost:8080/swagger-ui.html`

## Run tests

```bash
./mvnw verify
```

## Profiles

| Profile | Use | Swagger |
| --- | --- | --- |
| dev | Local development | On |
| test | CI | Off |
| prod | Production | Off |

## Contributing workflow

1. Create a Jira ticket (board: DVH).
2. Branch from `master`: `feature/DVH-<id>-short-name`.
3. Open a pull request; CI must pass.
4. Get a review, then merge. `master` is protected.

## Docs

- [High-level design](docs/HLD.md)
- [Entity relationship diagram](docs/ER-DIAGRAM.md)
- Low-level design per module: [user, vendor, auth](docs/lld/LLD-user-vendor-auth.md), [vehicle and availability](docs/lld/LLD-vehicle-availability.md), [booking](docs/lld/LLD-booking.md), [KYC and payment](docs/lld/LLD-kyc-payment.md), [notification, admin, tracking](docs/lld/LLD-notification-admin-tracking.md)
- [Frontend plan](docs/FRONTEND.md)
- [Architecture decision records](docs/adr)
- [Runbook](docs/RUNBOOK.md)
- API reference: Swagger UI (generated from code)
- Daily notes: [DEVLOG](docs/DEVLOG.md)
