# QLaundry — web

Aplikasi web QLaundry untuk mengelola order, pelanggan, layanan, promo, staf, dan laporan bisnis laundry. This is the React frontend of the monorepo; the backend, gateway and full local setup are described in the [root README](../README.md).

## Tech stack

| Layer | Library / Tool |
|---|---|
| Framework | React 19 + TypeScript 6 (strict) |
| Build | Vite 8 + Bun |
| Routing | React Router 7 |
| Charts | Recharts 3 |
| Icons | Lucide React |
| Styling | One global CSS file with CSS variables (dark/light theme), no Tailwind / CSS-in-JS |
| Tests | Vitest 4 (pure-logic unit tests, co-located `*.test.ts`) |
| Captcha | Cloudflare Turnstile (tenant registration) |

## Features

| Path | Page |
|---|---|
| `/register` | Register a laundry (tenant) + its super-staff account |
| `/confirm-registration` | Landing page of the confirmation email; activates the tenant, offers a resend on failure |
| `/login` | Login |
| `/forgot-password` | Reset password: username → emailed OTP → new password |
| `/dashboard` | Today's and this month's numbers, growth, status distribution, today's pickups/deliveries |
| `/orders/new` | Create an order: customer search, items, weight, priority, promo codes, up to 3 optional photos, "picked up immediately" |
| `/orders/history` | Order list with filters, status changes, payment, "view invoice" (opens the PDF in a new tab); "Start process" and "Change machines" pick the machines an order runs on, then "Start process" asks for the staff (empty = you) and "Change staff" re-assigns them; "Complete" asks for an optional proof photo, and the order's photos open full size from the detail drawer; "Export" builds an `.xlsx` (extra sheets past a million rows) or a quoted `.csv` (comma or tab separated) of the orders created in a date range (up to 366 days, picked in a two-month range calendar with quick ranges), optionally only for some services (up to 50), in the background |
| `/customers` | Customer book with order count, total spend and last order |
| `/services` | Laundry service price list (editing is super-staff only) |
| `/machines` | Washers, dryers and irons, with which order each one is busy on (editing is super-staff only, no delete) |
| `/promotions` | Promo codes: create, edit, pause/resume (super-staff only); "Export" (any staff) builds a per-promotion summary for a date range as Excel or CSV |
| `/staff` | Staff accounts and roles |
| `/reports` | Revenue trend by week/month/quarter/year and per-service breakdown |
| `/settings` | Your own account and profile photo |
| `/tenant-settings` | Business name, description, time zone and logo (super-staff only) |

On every signed-in page, the topbar bell shows unread staff notifications ("X assigned you to order …"), and new ones pop up bottom-left for a few seconds. Both come live over Server-Sent Events, and clicking one opens the order on `/orders/history`. When an order export (Excel or CSV) finishes you get "Your order export for … is ready to download" (click it to download; the file is available for 1 day) or a "failed" notice; a promotion export says "Your promotion export for … is ready to download" the same way (a failed one opens `/promotions`). A tab that stays in the background for a minute closes its stream and reopens it, catching up on anything missed, when you come back to it.

The sidebar shows the tenant logo top-left and your profile photo bottom-left, falling back to the QLaundry icon and your initials. Photos are cropped and converted to a 256×256 WebP in the browser, then uploaded straight to the storage bucket through a signed link. Choosing or removing a photo only changes the preview; nothing is uploaded or deleted until you click **Save changes**, and **Cancel** discards it.

Every date field uses the same calendar: a date range opens two months side by side with quick ranges (Last 7 days, This month, … or Next 7 days, Next month, … for promotions), and a date with a time opens one month with an hour and minute picker. Clicking a month title lets you jump by month and year. Nothing changes until you click **Apply**.

Order photos are resized in the browser so their longest side is at most 1024 px (a smaller image keeps its size, the proportions never change), saved as WebP at quality 0.75, and uploaded straight to the bucket through a signed link when you click **Create order** or **Complete order**.

All UI text is English; money is IDR (`formatCurrency`, `id-ID` locale).

## Architecture

Screaming architecture + clean architecture: every feature is a self-contained vertical slice.

```
src/
├── app/styles/       global.css — the design system (CSS variables, themes)
├── core/
│   ├── auth/         in-memory token store, session events
│   ├── config/       env.ts — typed env access (never read import.meta.env elsewhere)
│   ├── hooks/        shared hooks (useOnceEffect, usePaginatedList, …)
│   ├── http/         httpClient (get/post/put/patch/delete, token refresh, HttpError), eventStream (authenticated SSE)
│   ├── pagination/   cursor pagination types (after/before, pageSize)
│   ├── theme/        ThemeProvider, useTheme
│   ├── ui/           shared components (Button, Card, Modal, Drawer, PhoneInput, Toast, …)
│   └── utils/        format.ts, openUrlInNewTab.ts
├── features/         auth · customers · dashboard · machines · notifications · orders · promotions · reports · services · staff · tenant
└── shared/components Sidebar, Topbar
```

Each feature has four layers:

```
domain/          types & repository interfaces (no deps)
infrastructure/  repository implementations: API call ⇄ wire format
application/     use cases (orchestration, no React)
presentation/    React hooks (use*) + pages
```

- **Live-only**: every screen calls the real backend and surfaces errors. There is no mock or fallback data.
- **Endpoint paths** live in one `infrastructure/<feature>Endpoints.ts` per feature (`ORDER_ENDPOINTS`, `CUSTOMER_ENDPOINTS`, …). Repositories never inline a path string.
- **Errors**: a 4xx shows the backend's reason (the `detail` of its `ProblemDetail` body) in the toast or inline error; a 5xx shows a generic server-error message with the status code.
- **Auth**: the access token lives only in memory. A reload restores the session through the `refresh_token` httpOnly cookie, and a 401 from refresh logs you out.
- **Time zone**: the browser's zone is sent once, at tenant registration. After that, "today" and every report bucket follow the tenant's zone from the token, and no request carries a zone.
- **Lists** are cursor-paginated (`after`/`before`). A page-size picker (3/5/10/20/50) sits in each page's filter row.
- **Stat cards** on every page (staff, customers, services, promotions, reports, dashboard) come from analytics-service and cover the whole laundry, not just the rows on screen. Head-counts are totals; "new", spend and redemptions cover this month (from the 1st in the laundry's time zone). The customer list's orders/spend/last-order columns come from analytics too.

## Getting started

Run it behind the gateway as described in the [root README](../README.md), then open https://localhost:8100.

```bash
bun install
cp .env.example .env      # then set VITE_TURNSTILE_SITE_KEY
bun dev                   # Vite on :5173 (reached through the gateway)
```

## Environment

| Variable | `.env.example` | Meaning |
|---|---|---|
| `VITE_API_BASE_URL` | `/api` | Backend base URL. `/api` is the gateway's same-origin prefix, so there is no CORS. |
| `VITE_TURNSTILE_SITE_KEY` | — | Cloudflare Turnstile site key for the registration captcha |

## Scripts

```bash
bun dev            # dev server
bun run build      # tsc -b && vite build
bun run typecheck  # tsc -b, typecheck only
bun lint           # ESLint
bun run test       # Vitest, single pass
bun run test:watch # Vitest, watch mode
bun preview        # preview the production build
```
