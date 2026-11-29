# ADR-0001: Start as a modular monolith

Status: Accepted | Date: 2026-11-28

## Context
DVH is built by one developer on a small budget. It needs one database, simple deployment and fast iteration. Microservices would add network calls, distributed transactions, multiple deployments and higher hosting cost before there is any traffic.

## Decision
Build one Spring Boot application. Keep modules separate inside it (User, Vendor, Vehicle, KYC, Booking, Payment, Availability, Notification, Admin), each with its own entity, repository, service and controller.

## Consequences
- Positive: one deploy, local ACID transactions (needed for booking), easy debugging, cheap to host.
- Negative: whole app scales together; a bug in one module can affect all.
- Mitigation: modules do not reach into each other's repositories, so any module can be extracted later. First candidates: Notification, Payment, Tracking.
- No API gateway is needed until services are split.
