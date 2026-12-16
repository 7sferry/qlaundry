# analytics-service

Port **8105** · ClickHouse · Redis (streams, export jobs) · Backblaze B2 (export files)

Serves every stat card in the web app: dashboard, reports, staff, customers, services and promotions. It consumes events that [order-service](../order-service/README.md) (orders, price list), [user-service](../user-service/README.md) (staff, customers) and [promotion-service](../promotion-service/README.md) (promotions) publish to Redis streams, stores them in ClickHouse, and answers the read endpoints below. It also builds the order and promotion exports (Excel or CSV). It has no Postgres; the only personal data it holds is each order's customer name (for the export), never contact details.

Modules: `analytics-domain`, `analytics-core`, `analytics-gateway`, `analytics-web-service`, and `analytics-tools-service` (background jobs; only a health check on :8115; run exactly one).

## API

Paths as the controllers map them; through the gateway, prefix them with `/api`. Any staff role; scoped to the caller's tenant.

```
GET  /analytics/dashboard   ?date=yyyy-MM-dd (optional, not in the future)
     → {todayOrders, todayRevenue, monthOrders, monthRevenue, pendingOrders, inProgressOrders, readyOrders,
        revenueGrowth, ordersGrowth, statusDistribution: [{status, count}]}

GET  /analytics/report      ?period=WEEK|MONTH|QUARTER|YEAR
     → {period, totalOrders, totalRevenue, ordersGrowth, revenueGrowth,
        revenueTrend: [{period, revenue, orders}],
        serviceBreakdown: [{serviceId, serviceName, count, revenue, percentage}],
        statusDistribution: [{status, count}]}

GET  /analytics/staff             → {totalStaff, newStaff}
GET  /analytics/customer          ?period=WEEK|MONTH|QUARTER|YEAR (optional, default MONTH)
     → {totalCustomers, newCustomers, spend, averageSpend}
GET  /analytics/customer/top      ?period=… (optional, default MONTH) → {customers: [{customerId, totalOrders, totalSpend}]}
GET  /analytics/customer/totals   ?customerIds=a&customerIds=b (max 100)
     → {totals: [{customerId, totalOrders, totalSpend, lastOrderAt}]}
GET  /analytics/promotion         → {totalPromotions, activePromotions, expiringSoon, monthRedemptions}
GET  /analytics/service           → {totalServices, activeServices, popularServices, averagePrice}
POST /analytics/export/order      {from, to (yyyy-MM-dd), format?: XLSX|CSV, delimiter?: COMMA|TAB, serviceIds?: [id…]}
     → 202 {exportId, status, from, to, format, delimiter, serviceIds, expiresAt}
POST /analytics/export/promotion  {from, to (yyyy-MM-dd), format?: XLSX|CSV, delimiter?: COMMA|TAB}
     → 202 {exportId, status, from, to, format, delimiter, expiresAt}
GET  /analytics/export/download   ?kind=ORDER|PROMOTION&exportId= → {url, expiresAt, fileName, rowCount}
```

- **"This month"** means from the 1st, 00:00 in the tenant's time zone, until now. Counts like total staff, customers, services and promotions are tenant-wide totals as of now; "new", spend and redemption numbers cover this month.
- `averageSpend` is the period's spend divided by the customers who ordered in it. Top customers are the five biggest spenders in the period. Without `period` both mean this month.
- The report's `totalOrders`/`totalRevenue` cover the selected period; the growth numbers compare it with the period just before (last month, the previous 7 days, the previous ~3 months, the previous 12 months). `statusDistribution` counts orders created in the period, cancelled included.
- Customer totals are all-time and skip cancelled orders; a customer with no orders is absent.
- `activePromotions` are switched on and running right now; `expiringSoon` are switched on and end within the next 7 days.

- Revenue and order counts **exclude cancelled orders**.
- Days and months follow the **tenant's time zone** (from the login token), so all staff of one laundry see the same numbers.
- Growth compares this calendar month with the previous one, and is `0` when last month had nothing.
- `statusDistribution` covers orders created this month. `pendingOrders`, `inProgressOrders` and `readyOrders` count all open orders regardless of date.
- Report periods:
  - `WEEK`: the last 7 days, by day.
  - `MONTH`: this month, by day.
  - `QUARTER`: about three months, by week.
  - `YEAR`: the last 12 months, by month.
  - Empty buckets are returned as zero.

## Order export

"Export" on the order history page asks for a date range, optionally some services, and a format and returns at once; the file is built in the background and the staff member gets a notification when it is ready (or failed).

- **Columns**: order number, customer, service, unit, unit price, quantity, weight, subtotal, discount, total, promo codes, priority, status, created at, completed at. One row per order created in the range (in the tenant's time zone), soft-deleted orders left out, cancelled orders included, oldest first. Times are in the tenant's time zone. Orders written before the customer name reached analytics have an empty customer cell.
- **Range**: at most 366 days (both ends included); a longer range is a 400.
- **Services**: `serviceIds` limits the export to orders of those services (at most 50; empty or missing = every service). The file name stays the same.
- **Format**: `XLSX` (default) or `CSV`. A CSV is UTF-8 with a byte order mark (so Excel reads non-ASCII names correctly), CRLF line ends, a header row, every value in double quotes (a `"` inside becomes `""`), separated by `COMMA` (default) or `TAB`. Numbers are plain (`31500`, `3.5`), times `yyyy-MM-dd HH:mm`, promo codes joined with `, `. A text value starting with `=`, `+`, `-`, `@`, tab or carriage return gets a leading `'` so spreadsheet apps don't run it as a formula. Both formats are named `orders-<from>-to-<to>.xlsx|.csv`.
- **Size**: one query whose rows are streamed from ClickHouse straight into the file (ClickHouse sends them in blocks of about 65k rows), so memory stays flat. Nothing is cut off: an xlsx sheet holds 1,048,575 orders under its header, and when it is full the export carries on in a new sheet (`Orders`, `Orders 2`, …) with the same header.
- **One at a time**: a staff member with an export still running gets a 409. The slot frees itself after `active-ttl` (1h) if a worker dies.
- **Lifetime**: the file is uploaded to `report/<tenantId>/<exportId>.xlsx` (or `.csv`) in the shared B2 bucket and can be downloaded for **1 day**. The download endpoint signs a 10-minute link and only for the staff member who asked; after a day it answers 404. B2 removes the file itself through a lifecycle rule on `report/` (see the root README); its daily schedule means the file is hidden 1–2 days after upload and deleted a day or two later.
- **Retries**: a job stays pending in `analytics:export` (one queue for every export kind, worked one at a time per instance) until it finishes. If an instance dies mid-export, another one picks the job up after `reclaim.min-idle` (15m); after 3 attempts the export is marked failed and the staff member is told.
- **Notification**: `notification:staff:ORDER_EXPORT_READY` / `ORDER_EXPORT_FAILED`, consumed by [notification-service](../notification-service/README.md).

| Property | Default |
|---|---|
| `app.analytics.export.stream-key` / `job-key` / `active-key` | `analytics:export` / `…:job:` / `…:active:` (shared by every export kind) |
| `app.analytics.export.active-ttl` | `1h` |
| `app.clickhouse.stream-timeout` | `2m` (how long the export waits for ClickHouse to start sending rows; other reads use `app.clickhouse.timeout`, `10s`) |
| `app.analytics.export.reclaim.min-idle` / `max-deliveries` | `15m` / `5` |
| `app.notification.stream.staff.key` | `notification:staff:` (must match notification-service) |
| `app.storage.b2.*` | same bucket and `APP_STORAGE_B2_*` variables as user- and order-service; `download-ttl` `10m` |

## Promotion export

"Export" on the promotions page works like the order export (same range limit, formats, CSV rules, background job, 1-day lifetime, one running export per staff member, retries, same Redis queue) with its own notification types. A staff member can run one order export and one promotion export at the same time.

- **Rows**: one per promotion (soft-deleted ones left out) whose period overlaps the range, plus any promotion outside it that still has redemptions in it. Ordered by start, then code.
- **Columns**: code, name, type, active, combinable (`Yes`/`No`), usage limit (empty = unlimited), starts at, ends at, redemptions, discount given, order revenue. The last three count only non-cancelled, non-deleted orders created in the range (tenant time zone): redemptions = how many of them used the code, discount given = the sum of that code's discount on them, order revenue = the sum of their totals. An order that stacked two codes counts its total under both.
- **Name**: `promotions-<from>-to-<to>.xlsx|.csv`, uploaded to `report/<tenantId>/<exportId>…` like the order export. The xlsx is a single `Promotions` sheet.
- **Notification**: `notification:staff:PROMOTION_EXPORT_READY` / `PROMOTION_EXPORT_FAILED`.

## How data arrives

- order-service publishes every order and price-list change to `analytics:event:ORDER` / `analytics:event:LAUNDRY_SERVICE`; user-service publishes staff and customer registrations and deletions to `analytics:event:STAFF` / `analytics:event:CUSTOMER`; promotion-service publishes promotion creates, updates and toggles to `analytics:event:PROMOTION`.
- Each event is the full current state plus a version number. ClickHouse (`ReplacingMergeTree`) keeps the newest version, so duplicates and replays are harmless.
- Events are read in batches (up to 500 per read) and written with one insert per table per batch.
- A record that keeps failing is retried on its own, and after 5 attempts it moves to a dead-letter stream (`analytics:event:<AGGREGATE>:dlq`).
- Streams are trimmed to 7 days by `analytics-tools-service`, so if it isn't running they keep growing.

Settings under `app.analytics.stream.event.`:

| Property | Default |
|---|---|
| `poll.batch-size` / `poll.timeout` | `500` / `1s` |
| `reclaim.interval-minutes` / `reclaim.min-idle` / `reclaim.max-deliveries` | `1` / `60s` / `5` |
| `consumer` | `APP_STREAM_CONSUMER`, else the hostname (must differ per instance) |
| `reclaim.consumer-max-idle` | `1h` (an idle consumer with nothing pending is removed from the group; also on the export stream) |
| `trim-cron` / `retention-days` | `0 45 3 * * *` / `7` (set in `analytics-tools-service`) |

## Setup

```bash
cd analytics-service && docker compose up -d       # ClickHouse 25.8 — :8123 (http), :9000 (native)
docker exec -it clickhouse clickhouse-client --user analytics --password 12345    # SQL shell

cd analytics-service/analytics-web-service && ./mvnw spring-boot:run      # :8105
cd analytics-service/analytics-tools-service && ./mvnw spring-boot:run    # stream trim, one instance only
curl localhost:8115/actuator/health/liveness                              # {"status":"UP"}; use this one for restart checks
```

- Connection: `localhost:8123`, user `analytics`, password `12345`, database `qlaundry_analytics`.
- The schema (`analytics-gateway/sql/init.sql`) loads automatically, but **only on an empty volume**. To apply a schema change in dev, run `docker compose down -v && docker compose up -d`, then run the analytics backfill in order-, user- and promotion-service (see `reconcile.md`). On a shared environment, apply `ALTER`s by hand before order-service starts sending a new field.
- Query conventions: [`analytics-gateway/sql/init.md`](analytics-gateway/sql/init.md).
- Reconciling with Postgres, replaying the dead-letter stream, or a full rebuild: [`analytics-gateway/sql/reconcile.md`](analytics-gateway/sql/reconcile.md).

## Tests

```bash
./mvnw test     # from this folder or the repo root
```
