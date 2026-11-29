# DVH Runbook

How to deal with problems in a running environment. Update this file after every incident.

## Quick checks

| Check | How |
| --- | --- |
| App alive | `GET /actuator/health` returns UP |
| Which version runs | Check the deployed Docker image tag |
| Logs | Search by request id; start from the first ERROR |
| Database reachable | Health endpoint shows db status |

## Incident: many HTTP 500 errors

1. Check logs for the first stack trace around the time errors started.
2. Look for a recent deploy; if errors began right after, roll back (below).
3. Check database connectivity and disk space.
4. Fix, add a test that reproduces it, then document the cause here.

## Incident: API is slow

1. Check the database connection pool for exhaustion (HikariCP active vs max).
2. Look for N+1 queries in the slow endpoint (enable SQL logging temporarily in dev).
3. Check for long-running transactions holding booking row locks.
4. Confirm indexes exist on filtered columns.

## Incident: out of memory

1. Capture a heap dump if possible and restart the app.
2. Check for endpoints returning unpaginated lists.
3. Check for large file uploads handled in memory.

## Incident: users cannot log in

1. Confirm `JWT_SECRET` is set and unchanged across instances.
2. Check user status (blocked or inactive users cannot log in).
3. Check server clock; token expiry depends on it.

## Rollback

1. Redeploy the previous Docker image tag.
2. Flyway migrations are not reversed automatically. Migrations must be backward compatible (add columns before removing old ones), so the old version still works.
3. If a migration is faulty, add a new corrective migration; never edit an applied one.

## Secrets rotation

1. Generate a new `JWT_SECRET` and database password.
2. Update environment variables on the host.
3. Restart the app. Changing the JWT secret logs everyone out; this is expected.

## Contacts

Owner: Sourabh Dhole (GitHub: sourabhdhole83-gif)
