# QLaundry

A multi-tenant laundry management system: each laundry business (a *tenant*) manages its staff, customers, price list, orders, invoices, promo codes and business reports from one web app. Monorepo with a React frontend, five Java/Spring Boot services and an nginx gateway. The UI is in English.

## Features

- **Tenant onboarding** — a laundry registers itself (with a Cloudflare Turnstile captcha), confirms by email, and its first account becomes the super-staff. Unconfirmed registrations expire after 30 days.
- **Staff accounts** — `STAFF` and `SUPER_STAFF` roles, self-service profile, password reset by emailed OTP, no password reuse within 90 days, passwords that may not contain the account holder's own details, and escalating login protection: a Turnstile captcha after 3 failed attempts, then sign-in by an emailed one-time code after 4 more. Changing or resetting a password signs the account out everywhere.
- **Customers** — a per-tenant customer book with phone/email/address. Phone numbers are normalised (`0812…`, `62812…`, `+62 812…` are the same number).
- **Price list** — laundry services priced per kg or per unit, with categories, estimated hours and an optional express option (its own hours and price multiplier).
- **Machines** — the laundry's washers, dryers and irons. Staff pick the machines an order runs on when they start processing it and can swap them while it is in progress; a machine can't be on two in-progress orders at once.
- **Orders** — walk-in or registered customers, itemised clothing, express priority, pickup and delivery times, a status workflow (confirm → pickup → process → ready → deliver → complete, or cancel), and cash payment.
- **Order photos** — up to 3 optional photos of the garments when an order is created, and 1 optional proof photo when it is completed. The browser shrinks each to a WebP of at most 1024 px on its longest side (smaller images keep their size, the proportions never change) and uploads it to the same private B2 bucket as profile photos; the order detail shows them as thumbnails that open full size.
- **Excel export** — any staff member can export the orders created in a date range (up to 366 days), optionally only those of some services (up to 50), to an `.xlsx` file from the order history page (order number, customer, service, unit, price, quantity, weight, subtotal, discount, total, promo codes, priority, status, created and completed time). The file is built in the background from the analytics store, and a notification says when it can be downloaded, for 1 day. One export runs per staff member at a time; a range with more than 1,048,575 orders (an Excel sheet's limit) is cut off there, and the app says so.
- **Promotion export** — any staff member can export a summary of the promotions running in a date range (up to 366 days) from the promotions page, as `.xlsx` or `.csv`: one row per promotion with its code, name, type, active and combinable flags, usage limit, start and end, plus the redemptions, discount given and revenue of the non-cancelled orders created in the range that used it. Built in the background and announced by a notification, like the order export.
- **Staff notifications** — a staff member assigned to an order (by someone else or by themselves) gets a live pop-up and a bell badge, pushed over Server-Sent Events. Clicking one opens the order; clicking an export notification downloads the file.
- **Daily schedule** — today's due pickups and deliveries.
- **Invoices** — a PDF per order, opened in the browser through a 1-hour signed link.
- **Promo codes** — percentage or fixed-amount promotions with date windows, usage limits, discount caps, minimum subtotals and stacking rules. Several codes can be stacked on one order, and a live preview shows the discount before the order is saved.
- **Dashboard & reports** — today/month revenue and order counts, growth versus last month, status distribution, revenue trends by week/month/quarter/year, and a per-service breakdown, all in the tenant's own time zone.
- **Tenant settings** — business name, description, time zone and logo.
- **Profile photos** — each staff member can upload a photo, and a super-staff can upload the tenant's logo; both show in the sidebar. Images are converted to a small WebP in the browser and stored in a private Backblaze B2 bucket, uploaded and viewed through short-lived signed links.
- **Privacy** — customer and staff contact details are encrypted at rest (AES-256-GCM). The analytics store holds no contact details; the only personal data in it is each order's customer name, for the Excel export.

## Tech stack

| Layer | Technology |
|---|---|
| Frontend (`web/`) | React 19, TypeScript 6, Vite, Bun, React Router 7, Recharts |
| Backend | Java 25, Spring Boot 4.1 (Web MVC, Security, Data JPA, Data Redis), Jackson 3, Lombok, Maven |
| Architecture | Clean Architecture: one Maven module per layer (`domain` → `core` → `gateway` → `web-service`) per service |
| Databases | PostgreSQL (one schema per service), ClickHouse 25.8 (analytics) |
| Messaging & cache | Redis: cache, sessions, OTPs, and Redis Streams between services (transactional outbox) |
| Service-to-service | Spring HTTP interface clients, authenticated with per-caller API keys |
| Auth | Ed25519-signed JWT access tokens + rotating refresh tokens, Argon2 password hashing (`password4j`) |
| Documents & email | Thymeleaf, openhtmltopdf + jsoup (invoice PDF), Spring Mail (SMTP) |
| Gateway | nginx in Docker, HTTPS-only on a single origin |
| Tests & CI | JUnit 5, Mockito, AssertJ; GitHub Actions |

## Services

| Service | Port | Responsibility | Store | Docs |
|---|---|---|---|---|
| `user-service` | 8101 | Auth, tenants, staff, customers | Postgres `users`, Redis | [README](user-service/README.md) |
| `notification-service` | 8102 | Emails (registration, OTP, password changed) and live staff notifications (SSE) | Postgres `notif`, Redis | [README](notification-service/README.md) |
| `order-service` | 8103 | Price list, machines, orders, schedule, invoices | Postgres `orders`, Redis | [README](order-service/README.md) |
| `promotion-service` | 8104 | Promo codes and their redemption | Postgres `promotions`, Redis | [README](promotion-service/README.md) |
| `analytics-service` | 8105 | Every stat card: dashboard, reports, staff, customers, services, promotions; the order and promotion exports (Excel or CSV) | ClickHouse, Redis, B2 | [README](analytics-service/README.md) |

```
Browser ──https──▶ nginx gateway :8100 ──/api/*──▶ user / order / promotion / analytics services
                                      └──/*─────▶ Vite dev server :5173

user-service ──Redis Stream──▶ notification-service ──SMTP──▶ email
order-service ──Redis Stream──▶ notification-service ──SSE (/api/notification/stream)──▶ browser
order / user / promotion-service ──Redis Streams──▶ analytics-service ──▶ ClickHouse
analytics-service ──Redis Stream──▶ notification-service (order / promotion export ready / failed)
order-service ──HTTP /internal──▶ user-service (customer check), promotion-service (redeem / release)
```

Every screen calls a real backend. The frontend is documented in [`web/README.md`](web/README.md), and the system design in [`ARCHITECTURE.md`](ARCHITECTURE.md).

A GET query parameter that takes several values is sent comma-separated (`?staffIds=01AB,01CD`), never as repeated keys. Only ids, alphanumeric codes and enum names may be list parameters, so no item can contain a comma. Today that covers `customerIds` on `/analytics/customer/totals` and `/customer/names`, and `staffIds` on `/staff/names`.

## Repository layout

```
user-service/          user-domain, user-core, user-gateway, user-web-service, user-client, user-tools-service
order-service/         order-domain, order-core, order-gateway, order-web-service, order-tools-service
promotion-service/     promotion-domain, promotion-core, promotion-gateway, promotion-web-service, promotion-client, promotion-tools-service
notification-service/  notification-domain, notification-core, notification-gateway, notification-web-service, notification-tools-service
analytics-service/     analytics-domain, analytics-core, analytics-gateway, analytics-web-service, analytics-tools-service, docker-compose.yml (ClickHouse)
utils/                 identity-generator, cache-tools, token-manager, json-tools, internal-commons, crypto-tools,
                       pagination-tools, http-client, link-signer
web/                   React frontend
gateway/               nginx reverse proxy (docker-compose)
```

## Getting started

### Prerequisites

- Java 25 (Maven is bundled as `./mvnw`)
- Bun
- Docker (gateway and ClickHouse)
- PostgreSQL on `localhost:5432`, database `qlaundry`, user `postgres`
- Redis on `localhost:6379`, password `12345`
- An SMTP catcher on `localhost:1025`, e.g. Mailpit (needed to receive the registration confirmation email)
- OpenSSL (dev certificate)

### 1. Database and Redis

Create the database and one schema per service:

```sql
CREATE DATABASE qlaundry;
\c qlaundry
CREATE SCHEMA users;
CREATE SCHEMA orders;
CREATE SCHEMA promotions;
CREATE SCHEMA notif;
```

Tables are created by JPA (`ddl-auto: update`) the first time each service starts.

Seed the service-to-service API keys (dev values; until they exist, orders that carry a customer or promo code fail with 503):

```bash
redis-cli -a 12345 SET user:internal:key:order:v1 \
    e24b5b12e47219f45c43ce3c999d69cd3c5478b6d2fed822cd0cf4e3ea345b5e
redis-cli -a 12345 SET promotion:internal:key:order:v1 \
    0ad6b70012fc50e0f74531ea48191e1c911623cc73f614f99c273265e403c5a4
```

### 2. ClickHouse

```bash
cd analytics-service && docker compose up -d      # :8123 (http), :9000 (native); schema loads on first start
```

### 3. Backend

```bash
./mvnw install                                                              # from the repo root: all modules

cd user-service/user-web-service && ./mvnw spring-boot:run                  # :8101
cd notification-service/notification-web-service && ./mvnw spring-boot:run  # :8102
cd order-service/order-web-service && ./mvnw spring-boot:run                # :8103
cd promotion-service/promotion-web-service && ./mvnw spring-boot:run        # :8104
cd analytics-service/analytics-web-service && ./mvnw spring-boot:run        # :8105

cd user-service/user-tools-service && ./mvnw spring-boot:run                  # :8111 (health only)
cd notification-service/notification-tools-service && ./mvnw spring-boot:run  # :8112 (health only)
cd order-service/order-tools-service && ./mvnw spring-boot:run                # :8113 (health only)
cd promotion-service/promotion-tools-service && ./mvnw spring-boot:run        # :8114 (health only)
cd analytics-service/analytics-tools-service && ./mvnw spring-boot:run        # :8115 (health only)
```

Run each service in its own terminal. A `*-tools-service` runs a service's background jobs (outbox retries, saga and tenant expiry sweeps, stream trimming) and its one-shot backfills. Its only endpoint is a health check on its web service's port + 10 (`GET :8111/actuator/health/liveness` for user-service), which the gateway doesn't proxy. Exactly one instance of it should run. Start it after its web service, which creates the tables. It reads the same datasource, Redis and crypto variables as its web service.

### 4. Seed the lookup tables

Once every service has started once (so its tables exist), run each seed file against its schema:

```bash
psql -U postgres -d qlaundry -c "SET search_path TO users"      -f user-service/user-gateway/src/main/resources/init.sql
psql -U postgres -d qlaundry -c "SET search_path TO notif"      -f notification-service/notification-gateway/src/main/resources/init.sql
psql -U postgres -d qlaundry -c "SET search_path TO orders"     -f order-service/order-gateway/sql/init.sql
psql -U postgres -d qlaundry -c "SET search_path TO promotions" -f promotion-service/promotion-gateway/sql/init.sql
```

`psql` runs each `-c`/`-f` in the same session, so the `search_path` applies to the file. Seed once per database; the ids are fixed.

### 5. Frontend

```bash
cd web && bun install && bun dev                  # :5173, reached through the gateway
```

### 6. Gateway

nginx needs a self-signed certificate before it will start:

```bash
cd gateway && mkdir -p certs
MSYS_NO_PATHCONV=1 openssl req -x509 -newkey rsa:2048 -sha256 -days 825 -nodes \
  -keyout certs/dev.key -out certs/dev.crt -subj "/CN=localhost" \
  -addext "subjectAltName=DNS:localhost,IP:127.0.0.1"      # drop MSYS_NO_PATHCONV=1 outside Git Bash
docker compose up -d                                       # :8100 (https)

docker exec qlaundry-gateway nginx -s reload               # after editing nginx.conf
```

`gateway/certs/` is gitignored, so never commit the key. Chrome warns on the first visit (Advanced → Proceed).

### 7. Open the app

Go to **https://localhost:8100** (`http://` redirects there). Register a laundry, open the confirmation email in Mailpit, click the link, then log in.

nginx serves the frontend (including Vite HMR) and forwards `/api/*` to the owning service with the `/api` prefix stripped (`/api/auth/staff/login` → `/auth/staff/login`), so the browser sees a single origin and there is no CORS. It speaks HTTP/2, so every tab's notification stream shares one connection instead of using up the browser's six HTTP/1.1 connections per origin. The frontend's base URL is `VITE_API_BASE_URL=/api` in `web/.env`. `/internal/*` endpoints are never proxied.

### Configuration

Every secret in an `application*.yaml` is written as `${ENV_VAR:dev default}`, the same in every profile, so each service runs out of the box with dev values and any of them can be replaced from the environment. The dev defaults are public: set every variable below for anything shared, and regenerate the internal-key digests above for any real environment. A variable with no default (marked *required*) has no dev value; the feature that needs it fails until it is set. Service-specific settings and runbooks (key rotation, backfills, analytics reconciliation) are in each service's README.

| Variable | Services | Setting | Default |
|---|---|---|---|
| `SPRING_DATASOURCE_PASSWORD` | user, order, promotion, notification | Postgres password | `12345` |
| `SPRING_DATA_REDIS_PASSWORD` | all five | Redis password | `12345` |
| `APP_CRYPTO_KEYS_V1` | user, order, notification | AES-256-GCM key `v1` for PII at rest (each service has its own) | dev key |
| `APP_CRYPTO_BLIND_INDEX_KEY` | user, order, notification | HMAC key for blind indexes (each service has its own) | dev key |
| `APP_TOKEN_PRIVATE_KEY` | user | Ed25519 private key that signs access tokens | dev key |
| `TURNSTILE_SECRET_KEY` | user | Cloudflare Turnstile secret | *required* |
| `APP_STORAGE_B2_KEYID`, `APP_STORAGE_B2_APPLICATIONKEY` | user, order, analytics | Backblaze B2 application key (the same bucket and key for all three) | *required* |
| `APP_INTERNAL_USERSERVICE_APIKEY` | order | `<clientId>:<version>:<secret>` sent to user-service `/internal/` | dev key |
| `APP_INTERNAL_PROMOTIONSERVICE_APIKEY` | order (web + tools) | the same, sent to promotion-service | dev key |
| `APP_INVOICE_LINK_SECRET` | order | HMAC secret for signed invoice links | dev key |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | notification | SMTP login (e.g. a Gmail app password) | placeholder / *required* |
| `MAIL_SENDER` | notification | From address of every email | placeholder |
| `APP_CLICKHOUSE_PASSWORD` | analytics | ClickHouse password | `12345` |
| `CLICKHOUSE_PASSWORD` | `analytics-service/docker-compose.yml` | the ClickHouse container's password; must equal `APP_CLICKHOUSE_PASSWORD` | `12345` |
| `APP_STREAM_CONSUMER` | notification, analytics | this instance's consumer name in its Redis stream groups; must differ per instance | `HOSTNAME`, else `COMPUTERNAME`, else `notification-web-service-1` / `analytics-1` |

**Running more than one instance** of notification- or analytics-service: each instance reads the streams under its own consumer name, so they share the work without stepping on each other. In Docker and Kubernetes the container hostname already differs per instance; on plain hosts where `HOSTNAME` is not exported, or with two instances on one machine, set `APP_STREAM_CONSUMER` per instance. Entries left pending by an instance that stopped are picked up by the others, and its consumer is removed from the group once it holds nothing and has been idle for an hour.

Changing a crypto key or the token key on an existing database or session store makes the old data unreadable or the old tokens invalid; rotate them as the service READMEs describe instead of swapping them. `application-local.yaml` files are gitignored (`*local.*`), so real values for your own machine can sit there as defaults; never put them in `application.yaml`.

### File storage (Backblaze B2)

Staff photos, tenant logos, order photos and Excel exports need a Backblaze B2 bucket; without one the app runs, but changing a profile photo, creating/completing an order with a photo, or downloading an export answers 503 (an export fails and its notification says so). The free tier (10 GB stored, 2,500 downloads a day) is enough. In the Backblaze web console:

1. Create a **private** bucket (here `qlaundry`, endpoint `s3.us-east-005.backblazeb2.com`) with default encryption **SSE-B2**. Under **Caps & Alerts**, set every daily cap to $0 so nothing is ever billed.
2. Create an **application key** limited to that bucket with **Read and Write** access. Start user-, order- and analytics-service with `APP_STORAGE_B2_KEYID` and `APP_STORAGE_B2_APPLICATIONKEY` set to it (never put them in yaml). Endpoint, region and bucket default to the values above in every profile and can be overridden with `APP_STORAGE_B2_ENDPOINT`, `APP_STORAGE_B2_REGION` and `APP_STORAGE_B2_BUCKET`.
3. The bucket needs a CORS rule that lets the browser `PUT` to signed URLs, a lifecycle rule that removes hidden file versions, and one that hides Excel exports (`report/`) a day after upload. The web console can't add custom headers to a CORS rule, so set both through the B2 native API with your **master** key, which is needed to change bucket settings (PowerShell 7):

```powershell
$basic  = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes("${keyId}:${appKey}"))
$auth   = Invoke-RestMethod -Uri 'https://api.backblazeb2.com/b2api/v4/b2_authorize_account' -Headers @{Authorization = "Basic $basic"}
$api    = $auth.apiInfo.storageApi.apiUrl
$h      = @{Authorization = $auth.authorizationToken}
$bucket = (Invoke-RestMethod -Method Post -Uri "$api/b2api/v4/b2_list_buckets" -Headers $h -ContentType 'application/json' `
          -Body (@{accountId = $auth.accountId; bucketName = 'qlaundry'} | ConvertTo-Json)).buckets[0]
$bucket | Select-Object bucketName, bucketType, corsRules, lifecycleRules | ConvertTo-Json -Depth 6

$body = @{
    accountId      = $auth.accountId
    bucketId       = $bucket.bucketId
    corsRules      = @(@{
        corsRuleName      = 'qlaundry-web-upload'
        allowedOrigins    = @('https://localhost:8100')
        allowedOperations = @('s3_put')
        allowedHeaders    = @('content-type', 'cache-control')
        maxAgeSeconds     = 86400
    })
    lifecycleRules = @(
        @{fileNamePrefix = ''; daysFromHidingToDeleting = 1; daysFromUploadingToHiding = $null}
        @{fileNamePrefix = 'report/'; daysFromHidingToDeleting = $null; daysFromUploadingToHiding = 1}
    )
} | ConvertTo-Json -Depth 6
Invoke-RestMethod -Method Post -Uri "$api/b2api/v4/b2_update_bucket" -Headers $h -ContentType 'application/json' -Body $body |
    Select-Object bucketName, bucketType, corsRules, lifecycleRules | ConvertTo-Json -Depth 6
```

`b2_update_bucket` replaces the bucket's whole CORS and lifecycle lists (the first printout shows what was there). The two lifecycle rules overlap on `report/`, which B2 allows: for each setting the smallest non-null value of the matching rules wins, so an export is hidden by the `report/` rule and its hidden version deleted by the `''` rule. B2 runs lifecycle rules once a day, so an export is hidden 1–2 days after upload (a hidden file answers 404) and gone a day or two later; the 1-day download window itself is enforced by analytics-service. Add your production origin to `allowedOrigins` when you have one. Check the CORS rule with the same preflight the browser sends:

```powershell
curl.exe -i -X OPTIONS "https://qlaundry.s3.us-east-005.backblazeb2.com/staff/avatar/test.webp" `
    -H "Origin: https://localhost:8100" -H "Access-Control-Request-Method: PUT" `
    -H "Access-Control-Request-Headers: cache-control,content-type"
```

A `200` with `Access-Control-Allow-Origin: https://localhost:8100` means uploads will work; a `403` or no such header means the rule doesn't match.

## Tests and CI

```bash
./mvnw test                     # backend unit tests, from the repo root
cd web && bun lint && bun run build
```

`.github/workflows/backend-ci.yml` runs `./mvnw test` (Temurin JDK 25) on every push and on pull requests into `master`. The frontend isn't covered by CI.
