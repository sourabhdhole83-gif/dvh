# ADR-0003: Pessimistic locking to prevent double booking

Status: Accepted | Date: 2026-11-28

## Context
Two customers can request the same vehicle for overlapping hours at the same moment. If both requests read "free" before either inserts, both succeed and the vehicle is double-booked.

Two slots overlap when `existing.start < new.end AND existing.end > new.start`.

## Options considered
1. **Check then insert, no lock.** Simple but has a race condition. Rejected.
2. **Optimistic locking (`@Version`).** Good for low-conflict data; requires retry handling. Not ideal because a conflict here is costly.
3. **Pessimistic lock on the vehicle row.** The second request waits, then sees the first booking and fails cleanly.

## Decision
Inside one `@Transactional` method: load the vehicle with `PESSIMISTIC_WRITE` (`SELECT ... FOR UPDATE`), run the overlap query, then insert the booking as PENDING. An overlap returns HTTP 409.

## Consequences
- Positive: correctness guaranteed per vehicle; other vehicles are not blocked.
- Negative: requests for the same vehicle serialize; transactions must stay short.
- Supporting pieces: index on `bookings (vehicle_id, start_time, end_time)`; unpaid PENDING bookings expire through a scheduled job; a concurrency test with two threads proves only one booking succeeds.
