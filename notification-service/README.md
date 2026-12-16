# notification-service

Port **8102** · Postgres schema `notif` · Redis (streams) · SMTP

Sends emails and live staff notifications. It consumes email jobs that [user-service](../user-service/README.md) publishes to Redis streams, renders them with Thymeleaf, sends them over SMTP and records each sent email in `email_notifications`. It also consumes the staff-assignment events that [order-service](../order-service/README.md) publishes, stores one notification per staff member and pushes it to their open browser tabs over Server-Sent Events.

Modules: `notification-domain`, `notification-core`, `notification-gateway`, `notification-web-service`, and `notification-tools-service` (stream trim and the crypto backfill; only a health check on :8112; run exactly one).

```bash
cd notification-service/notification-web-service && ./mvnw spring-boot:run     # :8102
cd notification-service/notification-tools-service && ./mvnw spring-boot:run   # stream trim, one instance only
curl localhost:8112/actuator/health/liveness                                   # {"status":"UP"}; use this one for restart checks
```

## Emails

| Stream | Email | Template |
|---|---|---|
| `notification:email:TENANT_REGISTRATION` | Registration confirmation, with the link that activates the tenant | `templates/mail/tenant-registration.html` |
| `notification:email:FORGOTTEN_PASSWORD` | Password-reset OTP (valid 3 minutes) | `templates/mail/forgotten-password.html` |
| `notification:email:PASSWORD_CHANGED` | Security notice that the account password was changed (profile change or reset) | `templates/mail/password-changed.html` |

Templates are in `notification-gateway/src/main/resources/templates/mail/`. The confirmation link points at the **frontend** (`app.notification.confirmation.base-url`, `https://localhost:8100` in dev), whose `/confirm-registration` page activates the tenant.

- **Delivery**: user-service saves each email job in its own database first and publishes it only after that commit, so a job is never lost. A failed send stays pending in the stream's consumer group and is retried every 5 minutes, by whichever instance gets it first; after 10 attempts it moves to a dead-letter stream (`<stream>:dlq`). The consumer keeps running through Redis outages.
- **Retention**: `notification-tools-service` trims stream entries (and the dead-letter streams) after 7 days (`app.notification.stream.email.trim-cron`, `retention-days`, in its yaml). The durable record is user-service's `email_triggers` table.
- **Privacy**: recipients are stored encrypted (AES-256-GCM, `app.crypto.*`) and never logged.

## Staff notifications

When staff are assigned to an order ("Start process" assigns everyone picked, including yourself; "Change staff" only the newly added people), order-service publishes an event to `notification:staff:ORDER_STAFF_ASSIGNED`. When an order Excel export finishes, analytics-service publishes to `notification:staff:ORDER_EXPORT_READY` or `notification:staff:ORDER_EXPORT_FAILED`, and a promotion export to `notification:staff:PROMOTION_EXPORT_READY` or `notification:staff:PROMOTION_EXPORT_FAILED`, for the staff member who asked. This service stores a `staff_notifications` row per staff member and pushes it live.

Each notification carries `type`, `referenceId` and `referenceNumber`: the order id and number for `ORDER_STAFF_ASSIGNED`, the export id and its date range (`2026-11-01 to 2026-11-30`) for the export types.

| Endpoint | Purpose |
|---|---|
| `GET /notification/stream` | SSE stream for the signed-in staff member: a `ready` event on connect, a `notification` event per new notification, a keep-alive comment every 25 s, and an `evicted` event right before the server closes a stream pushed out by a newer one |
| `GET /notification/list?after=&before=&pageSize=` | Your notifications, newest first, cursor-paginated |
| `GET /notification/unreadCount` | `{count}` for the bell badge |
| `PATCH /notification/read` | Mark one as read: `{notificationId}` |
| `PATCH /notification/readAll` | Mark all as read |

- Every endpoint needs a staff access token, and the gateway serves them under `/api/notification/`.
- **Several instances**: a stream entry is handled by one instance, which republishes it on the Redis channel `notification:staff:push`, so every instance can reach the browsers connected to it.
- **Delivery** is at-least-once and deduplicated per `(event, staff)`. A push missed while a browser was offline shows up when it reconnects, since the client reloads the list then.

| Property | Default | |
|---|---|---|
| `app.notification.stream.staff.key` | `notification:staff:` | must match order- and analytics-service |
| `app.notification.push.channel` | `notification:staff:push` | pub/sub fan-out channel |
| `app.notification.sse.timeout` | `15m` | a stream is closed after this and the client reconnects |
| `app.notification.sse.heartbeat-seconds` | `25` | keep-alive interval |
| `app.notification.sse.max-connections-per-staff` | `5` | oldest tab gets an `evicted` event and is dropped beyond this |
| `app.notification.stream.email.consumer` / `staff.consumer` | `APP_STREAM_CONSUMER`, else the hostname | consumer name, must differ per instance |
| `app.notification.stream.reclaim.min-idle` / `max-deliveries` | `5m` / `10` | retry of a failed or abandoned entry, then dead-letter (`<stream>:dlq`) |
| `app.notification.stream.reclaim.interval-minutes` / `batch-size` | `1` / `100` | sweeper cadence and pending entries read per stream per tick |
| `app.notification.stream.reclaim.consumer-max-idle` | `1h` | an idle consumer with nothing pending is removed from the group |
| `app.token.public-key` | dev key | Ed25519 public key, same as the other verify-only services |

## Setup

- An SMTP server on `localhost:1025`. Mailpit is easiest: `docker run -d -p 1025:1025 -p 8025:8025 axllent/mailpit`, then read mail at http://localhost:8025.
- The sender address is `app.mail.sender`, and SMTP settings are under `spring.mail`.
- **Seed data**: `notification-gateway/src/main/resources/init.sql` (email types, staff notification types). Insert `ORDER_EXPORT_READY` (2), `ORDER_EXPORT_FAILED` (3), `PROMOTION_EXPORT_READY` (4) and `PROMOTION_EXPORT_FAILED` (5) into `staff_notification_types` before the first export of that kind finishes.
- The stream prefix `app.notification.stream.email.key` (`notification:email:`) must match user-service's.
- **Migrating an old database**: run the `ALTER`s in `notification-web-service/sql/migration.sql`, then run `notification-tools-service` once with `--spring.profiles.active=backfill` to encrypt existing rows (it exits when done).

## Tests

```bash
./mvnw test     # from this folder or the repo root
```
