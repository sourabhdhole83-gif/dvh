# DVH Entity Relationship Diagram

Target schema. Tables not built yet (vehicle onwards) may change during their phase. GitHub renders the Mermaid block below.

```mermaid
erDiagram
    USERS ||--o| VENDORS : "has profile"
    USERS ||--o{ KYC_DOCUMENTS : uploads
    USERS ||--o{ BOOKINGS : makes
    USERS ||--o{ NOTIFICATIONS : receives
    USERS ||--o{ REFRESH_TOKENS : owns
    VENDORS ||--o{ VEHICLES : owns
    VEHICLES ||--o{ VEHICLE_IMAGES : has
    VEHICLES ||--o{ BOOKINGS : "is booked in"
    VEHICLES ||--o{ AVAILABILITY_BLOCKS : "is blocked by"
    BOOKINGS ||--o{ PAYMENTS : "is paid by"
    BOOKINGS ||--o{ VEHICLE_LOCATIONS : tracks

    USERS {
        bigint id PK
        string name
        string email UK
        string password
        string role "ADMIN, CUSTOMER, VENDOR"
        string status "UserStatus"
        timestamp created_at
    }
    VENDORS {
        bigint id PK
        bigint user_id FK
        string business_name
        string approval_status
    }
    REFRESH_TOKENS {
        bigint id PK
        bigint user_id FK
        string token_id UK
        timestamp expires_at
        boolean revoked
    }
    VEHICLES {
        bigint id PK
        bigint vendor_id FK
        string type "CAR or BIKE"
        string brand
        string model
        string registration_no UK
        decimal price_per_hour
        string status
    }
    VEHICLE_IMAGES {
        bigint id PK
        bigint vehicle_id FK
        string object_key
    }
    KYC_DOCUMENTS {
        bigint id PK
        bigint user_id FK
        string doc_type
        string object_key
        string status
        bigint reviewed_by
    }
    BOOKINGS {
        bigint id PK
        bigint customer_id FK
        bigint vehicle_id FK
        timestamp start_time
        timestamp end_time
        string status
        decimal total_amount
        bigint version "optional optimistic lock"
    }
    PAYMENTS {
        bigint id PK
        bigint booking_id FK
        decimal amount
        string provider_ref UK
        string status
    }
    AVAILABILITY_BLOCKS {
        bigint id PK
        bigint vehicle_id FK
        timestamp from_time
        timestamp to_time
        string reason
    }
    NOTIFICATIONS {
        bigint id PK
        bigint user_id FK
        string channel
        string template
        string status
    }
    VEHICLE_LOCATIONS {
        bigint id PK
        bigint booking_id FK
        double lat
        double lng
        timestamp recorded_at
    }
```

## Notes

- `UK` = unique constraint, `PK` = primary key, `FK` = foreign key.
- Index on `bookings (vehicle_id, start_time, end_time)` for overlap checks.
- Money is `DECIMAL`; all times are stored in UTC.
- `payments.provider_ref` is unique so a repeated webhook cannot create a second payment.
