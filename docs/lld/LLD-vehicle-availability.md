# LLD: Vehicle and Availability modules

Status: Planned for Phase 3.

## Classes

| Class | Responsibility |
| --- | --- |
| `Vehicle` | Table `vehicles`: vendor, type (CAR or BIKE), brand, model, registration number (unique), price per hour, status |
| `VehicleImage` | Image rows holding only the object key |
| `AvailabilityBlock` | Time range where the vendor blocks a vehicle (maintenance, personal use) |
| `VehicleService` | CRUD with ownership checks, search |
| `StorageService` | Interface over MinIO now and S3 later: `upload`, `getUrl`, `delete` |
| `AvailabilityService` | Answers "is this vehicle free for this range" |

## Use cases

1. **Add vehicle (VENDOR, approved only):** validate, save, upload images through `StorageService`, store keys.
2. **Edit or delete:** only the owning vendor; a vehicle with future bookings cannot be deleted, only deactivated.
3. **Search (public):** filter by type, city or area, date range, price; paginated; only vehicles that are active and free for the range.
4. **Block time:** vendor adds a block; blocks cannot overlap confirmed bookings.

## Availability rule

A vehicle is free for `[start, end)` when there is no booking in PENDING or CONFIRMED status and no availability block with `block.from < end AND block.to > start`.

## Design notes

- Storage sits behind an interface so switching from MinIO to S3 changes configuration, not services (Dependency Inversion).
- Search uses a JPA `Specification` or a custom query with `Pageable`; avoid loading images in the list (N+1).
- Image upload limits: file type whitelist (jpg, png), size limit, random object keys.

## Tests to write

- Non-owner cannot edit a vehicle (403).
- Duplicate registration number returns 409.
- Search excludes vehicles blocked or booked in the range.
