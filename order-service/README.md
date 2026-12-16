# order-service

Port **8103** · Postgres schema `orders` · Redis (analytics events only)

Owns each laundry's price list, its machines, its orders, the daily pickup/delivery schedule and invoices. It verifies user-service's tokens (it can't issue them), calls [user-service](../user-service/README.md) and [promotion-service](../promotion-service/README.md) over `/internal/`, and feeds [analytics-service](../analytics-service/README.md) through a Redis stream.

Modules: `order-domain`, `order-core`, `order-gateway`, `order-web-service`, and `order-tools-service` (the four sweepers and the analytics backfill; only a health check on :8113; run exactly one).

Run both apps:

```bash
cd order-service/order-web-service && ./mvnw spring-boot:run     # :8103
cd order-service/order-tools-service && ./mvnw spring-boot:run   # outbox, notification, email and promo saga sweepers, one instance only
curl localhost:8113/actuator/health/liveness                     # {"status":"UP"}; use this one for restart checks
```

## API

Paths as the controllers map them; through the gateway, prefix them with `/api`. Everything is scoped to the caller's tenant.

### Price list

```
POST   /service/create   {name, description, pricePerUnit, unit, category, estimatedHours, expressHours?, expressMultiplier?, popular}   super-staff
GET    /service/list     ?name=&category=&activeOnly=&after=&before=&sortBy=&sortDir=&pageSize=   (activeOnly defaults to true)
PUT    /service/update   {serviceId, ...same fields..., active}                                                         super-staff
DELETE /service/delete   ?serviceId=   super-staff; refused while the service still has open orders
```

Express is optional per service: send `expressHours` (1 to `estimatedHours`) and `expressMultiplier` (at least 1) together, or leave both out for a service that offers no express. Without `estimatedDeliveryAt`, an order is due `expressHours` after pickup for `EXPRESS` and `estimatedHours` otherwise.

### Machines

```
POST   /machine/create   {name, type, description?}   super-staff
GET    /machine/list     ?name=&type=&activeOnly=&after=&before=&sortBy=&sortDir=&pageSize=   (activeOnly defaults to true; default sort NAME ASC)
                         → machines: [{id, name, type, description, active, inUse, currentOrderNumber}]
PUT    /machine/update   {machineId, name, type, description?, active}   super-staff
```

`type` is `WASHER`, `DRYER` or `IRONER`. Names are unique per tenant (case-insensitive). There is no delete: retire a machine with `active: false`. A machine is **in use** while it is on an `IN_PROGRESS` order; deactivating it then is a 409.

### Orders

```
POST   /order/create            see below
GET    /order/list              ?status=&priority=&customerId=&orderNumber=&from=&to=&after=&before=&sortBy=&sortDir=&pageSize=
GET    /order/detail            ?orderId=
GET    /order/schedule          ?date=yyyy-MM-dd   → today's (or that day's) due pickups and deliveries
PATCH  /order/confirm           {orderId, staffNotes?}
PATCH  /order/pickup            {orderId, staffNotes?}
PATCH  /order/process           {orderId, staffNotes?, machineIds?, staffIds?}   staffIds omitted/empty → the calling staff
PATCH  /order/assignMachines    {orderId, machineIds}   IN_PROGRESS only; replaces the order's machines ([] clears them)
PATCH  /order/assignStaffs      {orderId, staffIds?}   IN_PROGRESS only; replaces the order's staff (omitted/[] → the calling staff)
PATCH  /order/ready             {orderId, staffNotes?}
PATCH  /order/deliver           {orderId, staffNotes?}
PATCH  /order/complete          {orderId, staffNotes?, proofKey?}   proofKey = an uploaded proof photo (optional)
PATCH  /order/cancel            {orderId, staffNotes?}   reason goes in staffNotes
PUT    /order/payment           {orderId, paymentMethod?}   records cash received → PAID
POST   /order/attachment/uploadUrl  {contentType, contentLength}   → {objectKey, uploadUrl, headers, expiresAt}
```

`POST /order/create` body:

```
{customerId?, customerName, customerPhone, customerEmail?, customerAddress?,
 serviceId, items[], quantity, weightKg?, discount, priority, paymentMethod,
 pickupAt?, estimatedDeliveryAt?, notes?, promoCodes?, pickedUpImmediately?, attachmentKeys?}
```

- **Customer**: leave `customerId` empty for a walk-in. A given `customerId` is checked with user-service and must belong to your tenant (else 404). The customer's name and contact details, and the service's name and price, are copied onto the order so the invoice never changes afterwards.
- **Price** is always computed by the server: price per unit × weight (per-kg services, `weightKg` required) or × quantity, × the express multiplier for `EXPRESS` orders (a service without express rejects them with a 400), minus `discount` and any promo codes. The total can't go below zero.
- **Payment** is cash only for now. Any other `paymentMethod` is a 400.
- **Promo codes**: `promoCodes` is a set, so several codes can be stacked. They are redeemed in one call to promotion-service. Any rejected code fails the whole order (400), and promotion-service being unreachable is a 503. Responses list what each code granted under `promotions: [{promotionId, code, discountAmount}]`, and `discount` is the total of the manual discount plus every promo.
- **Photos**: `attachmentKeys` lists up to 3 photos already uploaded through `/order/attachment/uploadUrl` (see "Order photos" below). More than 3, a key outside your tenant's folder or one already on an order is a 400; a key that was never uploaded is a 404.
- **`pickedUpImmediately: true`** creates the order and moves it straight to `PICKED_UP` (through `CONFIRMED`) in the same request.
- Enum values travel as their exact names (`"EXPRESS"`, `"IN_PROGRESS"`, `"BED_LINEN"`). Unknown values are a 400.

**Status workflow** (one endpoint per step, no generic "set status"):

```
PENDING → CONFIRMED → PICKED_UP → IN_PROGRESS → READY → OUT_FOR_DELIVERY → COMPLETED
           └──────────────────────▶ IN_PROGRESS          READY ─────────────▶ COMPLETED
any non-final status → CANCELLED
```

An illegal move is a 400. `COMPLETED` and `CANCELLED` are final.

**Machines on an order**: `/order/process` takes the machines the order runs on (optional; none is allowed). While the order is `IN_PROGRESS`, `/order/assignMachines` swaps them. Every id must be an active machine of your tenant (else 404), and a machine already on another `IN_PROGRESS` order is a 409 naming that order. A machine is freed as soon as its order leaves `IN_PROGRESS`. `/order/detail` lists them under `machines: [{machineId, name, type}]`, with the name as it was when assigned.

**Order photos**: up to 3 drop-off photos on create and 1 optional proof photo on complete, stored in the Backblaze B2 bucket user-service uses for avatars (same `APP_STORAGE_B2_*` variables). The browser asks `/order/attachment/uploadUrl` for a 5-minute signed `PUT` (WebP only, 1 byte – 400 KB, both signed in), uploads straight to B2 with exactly the returned `headers`, then sends the returned `objectKey` with `/order/create` (`attachmentKeys`) or `/order/complete` (`proofKey`). The server checks the key is in `order/attachment/<your tenant>/`, not already used, and really uploaded as a WebP within the limit. `/order/detail` lists them under `attachments: [{attachmentId, type: DROP_OFF|COMPLETION_PROOF, url, createdAt}]`, each `url` a 1-hour signed download link (`null` if it couldn't be signed). Photos are never deleted; an upload that never makes it onto an order stays in the bucket.

**Order numbers** look like `INV-20261015-…`, dated in the tenant's time zone.

**Customer totals** (orders, spend, last order per customer) are served by [analytics-service](../analytics-service/README.md), not here.

### Invoices

```
GET    /invoice/link         ?orderId=   → {token, expiresAt}   (requires login)
GET    /public/invoice/pdf   ?token=     → application/pdf      (no login; the signed token is the auth)
```

"View invoice" works like a presigned S3 link. The app mints a 1-hour, HMAC-signed, tenant-scoped token, then opens `/api/public/invoice/pdf?token=…` in a new tab, and the browser shows the PDF inline. Rotating `app.invoice.link.secret` invalidates every outstanding link. Every unauthenticated endpoint lives under `/public/`.

## Promo redemption safety net

A promo code is claimed in promotion-service before the order is saved here. If anything fails afterwards, this service releases the claim right away. If it can't (it crashed mid-request, promotion-service was down, a reply timed out), the `order_promotion_sagas` table remembers the attempt. A scheduled sweeper in `order-tools-service` (hourly by default) then either confirms the order exists or releases the codes, so the tools app needs promotion-service and the same `app.internal.promotion-service.api-key`. Settings (in `order-tools-service`'s yaml):

| Property | Default | Meaning |
|---|---|---|
| `app.promotion.saga.sweep-interval-hours` | `1` | how often the sweeper runs |
| `app.promotion.saga.grace-period` | `90m` | how long a pending row is left alone before it is swept |
| `app.promotion.saga.sweep-batch-size` | `100` | rows per sweep |

## Analytics events

Every change to an order or a price-list entry also writes an `analytics_events` row in the same transaction, published to the `analytics:event:ORDER` / `analytics:event:LAUNDRY_SERVICE` Redis streams after commit. If Redis is down, the order still saves and a sweeper in `order-tools-service` republishes the event later (settings in its yaml).

| Property | Default |
|---|---|
| `app.analytics.outbox.sweep-interval-minutes` | `5` |
| `app.analytics.outbox.grace-period` | `2m` |
| `app.analytics.outbox.sweep-batch-size` | `200` |

**Backfill** (load existing data into analytics, or rebuild it):

```bash
cd order-tools-service
./mvnw spring-boot:run -Dspring-boot.run.profiles=analytics-backfill
./mvnw spring-boot:run -Dspring-boot.run.profiles=analytics-backfill \
    -Dspring-boot.run.arguments=--app.analytics.backfill.tenant-id=<tenant id>     # one tenant
```

It exits when done and is safe to rerun. Reconciliation queries are in [`analytics-service/analytics-gateway/sql/reconcile.md`](../analytics-service/analytics-gateway/sql/reconcile.md).

## Staff notifications

"Start process" (`/order/process`) and "Change staff" (`/order/assignStaffs`) write a `notification_events` row in the same transaction and publish it to the `notification:staff:ORDER_STAFF_ASSIGNED` Redis stream after commit; [notification-service](../notification-service/README.md) turns it into live notifications. Start process notifies everyone assigned, including the caller; Change staff notifies only the newly added staff. If Redis is down the change still saves and a sweeper in `order-tools-service` republishes the event (settings in its yaml).

| Property | Default |
|---|---|
| `app.notification.stream.staff.key` | `notification:staff:` |
| `app.notification.outbox.sweep-interval-minutes` | `1` |
| `app.notification.outbox.grace-period` | `2m` |
| `app.notification.outbox.sweep-batch-size` | `200` |

## Setup notes

- **Seed data**: `order-gateway/sql/init.sql` (statuses, priorities, payment methods/statuses, clothing types, units, categories, saga statuses, analytics lookups, notification lookups, machine types, order attachment types). Until the analytics lookups are seeded, every order write fails; until the notification lookups are seeded, start process and change staff fail; until the machine types are seeded, `/machine/create` fails; until the order attachment types are seeded, creating or completing an order with a photo fails.
- **Dependencies**: user-service (`:8101`) for orders with a `customerId`, and promotion-service (`:8104`) for orders with `promoCodes`. Walk-in orders without promo codes need neither.
- **Internal API keys**: `app.internal.user-service.api-key` and `app.internal.promotion-service.api-key`, each `order:<version>:<secret>`. The callees must have the matching digests in Redis (see the root README).
- **Photo storage**: `app.storage.b2.*` (endpoint, region, bucket default to the shared `qlaundry` bucket; keys only from `APP_STORAGE_B2_KEYID`/`APP_STORAGE_B2_APPLICATIONKEY`). Without keys the service still starts, and only photo calls answer 503.
- **Encryption**: the customer contact snapshot on each order is AES-256-GCM-encrypted (`app.crypto.*`).
- The invoice template is `order-gateway/src/main/resources/templates/invoice/order-invoice.html`.

## Tests

```bash
./mvnw test     # from this folder or the repo root
```
