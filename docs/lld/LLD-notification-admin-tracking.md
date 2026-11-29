# LLD: Notification, Admin and Tracking modules

Status: Notification in Phase 6, Admin in Phases 2 and 5, Tracking later (Phase 7). These are outline-level designs.

## Notification

| Class | Responsibility |
| --- | --- |
| `Notification` | Log row: user, channel, template, status |
| `NotificationService` | Sends emails with `@Async` on a dedicated thread pool |
| `EmailTemplate` | Template names and placeholders |

Events that send email: registration, vendor approved or rejected, KYC approved or rejected, booking confirmed (customer and vendor), booking cancelled, booking expiring soon.

Design: send after the transaction commits (`@TransactionalEventListener(phase = AFTER_COMMIT)`) so no email goes out for a rolled-back booking. A failed email is logged and retried a limited number of times; it never fails the booking.

## Admin

| Use case | Endpoint | Notes |
| --- | --- | --- |
| List pending vendors | GET `/admin/vendors?status=PENDING` | Paginated |
| Approve or reject vendor | PATCH `/admin/vendors/{id}/approve` | Notifies the vendor |
| Review KYC | PATCH `/admin/kyc/{id}/review` | Needs a reason when rejecting |
| Block or unblock user | PATCH `/admin/users/{id}/status` | Revoke refresh tokens when blocking |
| View all bookings and payments | GET `/admin/bookings`, `/admin/payments` | Filters and pagination |

All admin endpoints use `@PreAuthorize("hasRole('ADMIN')")`. Every admin action is written to an audit log (who, what, when).

## Tracking (planned)

| Class | Responsibility |
| --- | --- |
| `VehicleLocation` | Table `vehicle_locations`: booking, lat, lng, recorded time |
| `TrackingService` | Accepts location points, returns the latest point |
| `TrackingController` | Device ingest endpoint and vendor read endpoint |

Rules:
- Tracking is active only while the booking status is ACTIVE (handover to return).
- A vendor can read locations only for bookings on their own vehicles.
- The device authenticates with its own credential, not a user JWT.
- Old points are deleted or archived after a retention period.
- Geofence alert (later): compare each new point with an allowed area and notify the vendor when crossed.

Open decisions: GPS hardware or provider, update frequency, retention period, and privacy notice for customers.

## Tests to write

- No email is sent if the booking transaction rolls back.
- A vendor cannot read another vendor's vehicle location.
- Location points are rejected when the booking is not ACTIVE.
