# DVH - Dhole Vehicle Hub

Self-drive vehicle (car and bike) rental platform. Customers book by the hour (minimum 12 hours), vendors list and manage vehicles, admins approve vendors and KYC.

Customer-facing brand: "DVH - Car Rentals".

## Tech stack

Java 21, Spring Boot, Spring MVC, Spring Data JPA (Hibernate), MySQL, Flyway, MapStruct, Jakarta Validation, Spring Security with JWT, MinIO (planned, S3 later), Swagger (OpenAPI), JUnit 5 and Mockito.

## Architecture in one line

Layered Spring Boot monolith (Controller, Service, Repository) with one module per business area. See [docs/HLD.md](docs/HLD.md) and [docs/adr](docs/adr).

## Modules

User, Vendor, Vehicle, KYC, Booking, Payment, Availability, Notification, Admin.

## Run locally

Prerequisites: JDK 21, Docker. Commands below are for Git Bash, macOS or Linux.

**1. Create your `.env` file** (first time only, this overwrites an existing `.env`)

```bash
cp .env.example .env
```

**2. Fill in the values in `.env`**

Keep comments on their own lines. A comment after a value becomes part of the value.

```properties
# MySQL from docker-compose runs on host port 3307
DB_URL=jdbc:mysql://localhost:3307/dvh?createDatabaseIfNotExist=true
# Database user
DB_USERNAME=root
# Any password you choose, Docker sets it on first start
DB_PASSWORD=<your-password>
# Must be Base64, generate with: openssl rand -base64 32
JWT_SECRET=<base64-secret>
```

**3. Start MySQL**

```bash
docker compose up -d
```

**4. Run the app** (`dev` is the default profile, Flyway creates the schema on start)

```bash
./mvnw spring-boot:run
```

On Windows PowerShell or CMD use `.\mvnw.cmd spring-boot:run`.

Swagger UI (dev profile only): `http://localhost:5555/swagger-ui.html`

## Run tests

Start MySQL first (`docker compose up -d`).

```bash
./mvnw verify
```

## Profiles

| Profile | Use | Swagger |
| --- | --- | --- |
| dev | Local development | On |
| prod | Production | Off |

## Contributing workflow

1. Create a Jira ticket (board: DVH).
2. Branch from `master`: `feature/DVH-<id>-short-name`.
3. Open a pull request.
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