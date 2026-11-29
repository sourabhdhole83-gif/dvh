# LLD: Booking module

Status: Planned for Phase 4. This is the most important module; see ADR-0003.

## Classes

| Class | Responsibility |
| --- | --- |
| `Booking` | Table `bookings`: customer, vehicle, start, end, status, total amount |
| `BookingStatus` | PENDING, CONFIRMED, ACTIVE, COMPLETED, CANCELLED, EXPIRED |
| `BookingService` | Create, cancel, confirm, start, complete |
| `PricingService` | Calculates amount on the server from price per hour and duration |
| `BookingExpiryJob` | Scheduled job that expires unpaid PENDING bookings |

## State machine

```
PENDING --payment ok--> CONFIRMED --handover--> ACTIVE --return--> COMPLETED
PENDING --timeout-----> EXPIRED
PENDING or CONFIRMED --cancel--> CANCELLED
```

Only the transitions above are allowed. Any other transition throws a business rule exception (400).

```java
public enum BookingStatus {                  // all possible booking states
    PENDING, CONFIRMED, ACTIVE, COMPLETED, CANCELLED, EXPIRED;

    public boolean canMoveTo(BookingStatus next) {   // guards every status change
        return switch (this) {                       // pick rules by current state
            case PENDING   -> next == CONFIRMED || next == EXPIRED || next == CANCELLED; // before payment
            case CONFIRMED -> next == ACTIVE || next == CANCELLED;  // paid, not yet picked up
            case ACTIVE    -> next == COMPLETED;     // on rent, can only be returned
            default        -> false;                 // terminal states never change
        };
    }
}
```

## Create booking (single transaction)

1. Validate: end after start, duration at least 12 hours, start not in the past.
2. Check the customer's KYC is APPROVED.
3. Lock the vehicle row (`PESSIMISTIC_WRITE`).
4. Check availability blocks and overlapping bookings; conflict returns 409.
5. Calculate the amount on the server.
6. Save booking as PENDING with an expiry time.

## Cancel rules (MVP)

- Customer can cancel before the start time; vendor and admin can cancel with a reason.
- Cancelling releases the slot immediately.
- Refund rules are out of scope for the MVP.

## Tests to write

- Booking shorter than 12 hours returns 400.
- Overlapping booking returns 409.
- Two parallel requests for the same slot: exactly one succeeds.
- Illegal status transition is rejected.
- Expiry job releases an unpaid booking.
