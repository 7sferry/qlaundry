# user-service

Port **8101** · Postgres schema `users` · Redis

Handles authentication, tenants (laundry businesses), staff accounts and customers, and is the only service that issues tokens. It also produces the email jobs that [notification-service](../notification-service/README.md) sends.

Modules: `user-domain`, `user-core`, `user-gateway`, `user-web-service`, `user-client` (the HTTP interface other services use to call its `/internal/` endpoint), and `user-tools-service` (background jobs and backfills; only a health check on :8111; run exactly one).

Run both apps:

```bash
cd user-service/user-web-service && ./mvnw spring-boot:run     # :8101
cd user-service/user-tools-service && ./mvnw spring-boot:run   # outbox sweep and pending-tenant expiry, one instance only
curl localhost:8111/actuator/health/liveness                   # {"status":"UP"}; use this one for restart checks
```

## API

Paths as the controllers map them; through the gateway, prefix them with `/api`.

### Auth

```
POST   /auth/tenant/registration          register a laundry + its first (super-staff) account; Turnstile captcha
GET    /auth/tenant/confirmRegistration   ?tenantId=&token=  → activates the tenant
POST   /auth/tenant/resendConfirmation    {tenantId}         → new confirmation email
POST   /auth/staff/registration           add a staff account to an active tenant
POST   /auth/staff/login                  {username, password}; after repeated failures also {captchaToken} or {username, otp}
POST   /auth/staff/refresh
POST   /auth/staff/forgottenPassword      {username}                       → {email} (masked); emails an OTP
POST   /auth/staff/submitOtp              {username, otp}                  → {resetToken} (single use, 5 min)
POST   /auth/staff/resetPassword          {username, password, resetToken}
DELETE /auth/staff/logout
```

- A new tenant is `PENDING` until its confirmation link is clicked; its staff can't log in before then. The link is valid for 24 hours (resend for a new one), and a tenant that never confirms is removed after 30 days, freeing its username.
- Login returns a short-lived access token (Ed25519-signed JWT, 15 min) and sets an HTTP-only `refresh_token` cookie scoped to `/auth`. The access token carries the tenant id, role and the tenant's `timeZone`.
- Usernames are 5 to 50 characters: letters, digits and underscore.
- Passwords are hashed with Argon2. A new password can't equal the current one or any password used in the last 90 days, and (registration, `/staff/profile`, reset) can't contain the account's username, full name or any name word, the tenant name or tenant username, any email (with or without its domain) or phone number (with or without country code) — rejected with **422** and the reason in `detail`.
- Changing the password through `/staff/profile` or resetting it expires every refresh session of that staff and clears the `refresh_token` cookie; an already-issued access token stays valid until it expires on its own.
- **Login challenges**: logins are never blocked, they escalate per username (existing or not). After **3** failed logins (each within 15 minutes of the previous one) the login must carry a valid Cloudflare Turnstile token (`captchaToken`), otherwise it is answered with **428** and `challenge: "CAPTCHA"`. After **4 more** (7 in total), password login is refused with **428** and `challenge: "OTP"`; the user requests a code with `POST /auth/staff/forgottenPassword` and signs in with `{username, otp}` (no password). Failed logins (400) also carry the current `challenge`. A successful login, a completed password reset, or 15 quiet minutes reset the level. State is in Redis (`login:attempt:<sha256(username)>`, `login:otp-attempt:<sha256(username)>`); to reset a username early `redis-cli -a 12345 DEL login:attempt:$(printf '%s' <username> | sha256sum | cut -d' ' -f1)`.
- Every auth endpoint writes one line per call to `logs/user-auth-audit.log` (logger `AUTH_AUDIT`): `action`, `result` (`SUCCESS`/`FAILURE`/`CHALLENGED`), `userId`, `subject` (the username or tenant id the caller named), `ip`.
- **Timing**: endpoints that give the same answer whether or not an account exists also take about the same time. `forgottenPassword` and `resendConfirmation` never answer in under 300 ms. `tenant/registration` never answers in under 1 s, counted from after the captcha check. Each floor adds up to 100 ms of random jitter. A login for an unknown username still runs one Argon2 check against a dummy hash, so it costs the same as a wrong password.

### Staff

```
GET    /staff/list        rows include role (STAFF / SUPER_STAFF)
GET    /staff/detail
DELETE /staff/delete      ?username=   super-staff only; not your own account
PUT    /staff/profile     {fullName, description, emails, phones, addresses}   always the signed-in staff
```

### Tenant settings

```
GET    /tenant/detail     → {tenantName, description, timeZone}   super-staff only
PUT    /tenant/update     {tenantName, description, timeZone}     super-staff only
```

Both always act on the caller's own tenant. The time zone (an IANA id such as `Asia/Jakarta`) decides what "today" means for the dashboard, schedule and order numbers. It is captured from the browser at registration and defaults to `UTC`. Staff pick up a change at their next token refresh.

### Customers

```
POST   /customer/registration   {fullName, phone, email, address, notes}
GET    /customer/list           ?fullName=&phone=&after=&before=&sortBy=&sortDir=&pageSize=
GET    /customer/detail         ?customerId=
GET    /customer/names          ?customerIds=a&customerIds=b   → {customers: [{customerId, fullName}]}   names only, up to 100 ids
PUT    /customer/update         {customerId, fullName, phone, email, address, notes}
DELETE /customer/delete         ?customerId=   super-staff only (soft delete)
```

- Phone numbers are normalised to E.164 before saving: `0812 3456 7890`, `62812…`, `812…` and `+62 812…` all become `+62812…` (Indonesia is the default dial code). `?phone=` matches the exact normalised number.
- Duplicate phone numbers or emails are allowed, e.g. family members sharing one number.

### Internal (not exposed by the gateway)

```
GET    /internal/customer/verification   ?customerId=&tenantId= → {customerId, tenantId, valid}
```

order-service calls this before attaching a customer to an order. It requires `X-Internal-Api-Key` and returns only a yes/no answer, never customer data.

## Lists and paging

List endpoints are cursor-paginated: pass the `after` token from a response to get the next page, or `before` to go back. `pageSize` defaults to 3 and is capped at 50.

## Setup notes

- **Seed data**: `user-gateway/src/main/resources/init.sql` (roles, session types, tenant statuses, email trigger types/statuses, analytics aggregates/statuses).
- **Analytics events**: registering or deleting a staff member or customer writes an `analytics_events` row and publishes it to `analytics:event:STAFF` / `analytics:event:CUSTOMER` after commit (ids, role and timestamps only — no names or contacts). A sweeper in `user-tools-service` republishes anything Redis missed. Load existing rows into analytics with `./mvnw spring-boot:run -Dspring-boot.run.profiles=analytics-backfill` from `user-tools-service` (safe to rerun; exits when done).
- **Captcha**: registration is verified with Cloudflare Turnstile. Set `app.turnstile.secret-key` here and `VITE_TURNSTILE_SITE_KEY` in `web/.env`.
- **Emails** go out through the `notification:email:*` Redis streams, so notification-service and an SMTP catcher must be running to receive them.
- **Encryption**: staff and customer contact details are stored AES-256-GCM-encrypted, with keys under `app.crypto.*`. To move new writes onto another key without a restart, add it to `app.crypto.keys` and `SET user:encrypt:version v2` in Redis. Never remove a key that was ever used.
- **Migrating an old database**: `user-web-service/sql/migration.sql` documents the manual `ALTER`s. After running them, run `user-tools-service` once with `--spring.profiles.active=backfill` to encrypt existing rows (it exits when done).

## Internal API keys

order-service authenticates to `/internal/` with `X-Internal-Api-Key: <clientId>:<version>:<secret>`. This service stores only `SHA-256(secret)`, in Redis at `user:internal:key:<clientId>:<version>`, with the yaml `app.internal.clients` map as a fallback while Redis is unreachable. Keys work only on `/internal/` paths.

**Rotation**: the new version must be accepted before anyone sends it, and the old one removed only after nobody does.

```bash
SECRET=$(openssl rand -base64 32); printf '%s' "$SECRET" | sha256sum        # 1. new secret + digest
redis-cli -a 12345 SET user:internal:key:order:v2 <digest>                  # 2. accept v2 (no restart)
# 3. set APP_INTERNAL_USERSERVICE_APIKEY=order:v2:$SECRET and restart order-service
# 4. grep 'authenticated as order using key v1' logs/user-web-service.log   (all instances)
redis-cli -a 12345 DEL user:internal:key:order:v1                           # 5. retire v1
```

- Always do step 2 before step 3. Rolling back is free until step 5.
- The yaml baseline can't be revoked with `DEL`. Promote its successor into yaml at the next deploy.
- In an emergency, `DEL` the compromised version immediately. Only orders that carry a `customerId` will fail (503) until order-service has the new key.
- Never reuse a version id.

## Tests

```bash
./mvnw test     # from this folder or the repo root
```
