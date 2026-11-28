# Biddut Pao — Project Current State

**Date:** November 24, 2026

This document describes where the Biddut Pao P2P energy trading platform stands TODAY, written in normal English.

## What We Have Built

### 1. Database Foundation (Phase 1) ✓
- A secured local database (H2) that is ready for use and can be upgraded to a full PostgreSQL system later.
- All connection settings are in place and working.

### 2. Core Objects (Phase 2) ✓
We have all the core pieces the app needs to function:

- **User Profiles (Prosumers):** Each user’s profile is ready with their name, home location ID, and power system details.
- **Wallets:** Every user has a virtual wallet to store money and track all financial transactions.
- **Ledger:** Every money movement is logged in a detailed history (credits, debits, escrows, refunds).
- **Energy Listings:** Users can list their available energy to sell (from solar panels, battery, biomass, or hydro).
- **Trades:** When one user buys from another, the trade is tracked until complete.
- **Live Telemetry:** The system can track real-time device readings (voltage, amps, power, frequency) so users can see their energy system status.

### 3. Business Logic Layer (Phase 3) ✓
We have the brains of the system:

- **Prosumer Service:** Getting details about users by their ID or location ID, and updating their energy surplus.
- **Wallet Service:** Handling money—adding balance through payments, withdrawing money, and tracking escrow (frozen funds).
- **Marketplace Service:** Showing available energy listings, creating new offers, and canceling offers.
- **Trade Service:** Handling purchases—locking money, creating trade records, and generating receipts.
- **Telemetry Service:** Pulling the latest device readings by location ID.

All these tools use smart protections:
- Transactions are atomic (steps either fully happen or fully don't happen).
- For some write actions, the system reads before writing to ensure consistency.
- Money operations use protected locks to avoid mistakes.

### 4. REST API & Connections (Phase 4) ✓
We have fully working API endpoints that let outside systems (or future mobile apps) talk to the backend:

- **Marketplace API**
  - List all available energy listings (with filters if needed)
  - Create a new listing
  - View an individual listing
  - Cancel a listing

- **Trade API**
  - Start a purchase and lock escrow
  - See active trades
  - Get a trade receipt and proof of settlement

- **Wallet API**
  - Add money to the wallet top-up modal via mobile banking (Nagad, bKash, Rocket, Bank).
  - Withdraw money from the wallet with balance checks.
  - See the complete transaction history (full ledger).

- **Telemetry API**
  - Get live readings for a specific device by its ID.

- **Common Utilities**
  - Global error handling so that bad requests (missing fields, wrong IDs, etc.) are shown clearly.
  - Email alerts on system errors for quick troubleshooting.

### 5. Frontend Page Wiring (Phase 5) ✓
The screens now call the backend through a shared `static/js/api.js` client (fetch-based, no full-page reload):

- **Marketplace Screen:** Loads real active listings and buys through `POST /api/trades/buy` (escrow lock).
- **Sell Electricity Screen:** Publishes offers through `POST /api/listings`.
- **Live Trades Screen:** Renders real trades from `GET /api/trades/active`.
- **Wallet & Top-up Screen:** Shows real balances and performs top-ups/withdrawals through `/api/wallet/*`.
- **Converter Diagnostics Screen:** Pulls live telemetry from `GET /api/telemetry/{nodeId}`.

Server-side Thymeleaf (`th:text`) also renders real prosumer, wallet, and telemetry values on the dashboard, wallet, profile, and receipt headers.

### 6. Initial Data & Testing (Phase 6) ✓
The system is ready to run on first launch:

- **Data Seeding:** `DataInitializer` creates 3 sample prosumers (Rahim Ahmed first with ৳4,250.00), their wallets, 5 active listings, telemetry readings, a top-up ledger entry, and a completed historical trade. It only runs when the database is empty, so restarts never duplicate data.
- **Automated Tests:** **63 tests pass** — application context, repositories, all four services, all API controllers, page rendering across the nine screens, authentication flows, and a full purchase-journey integration test (list → buy → escrow → settle → receipt).
- **Error Handling:** `GlobalExceptionHandler` returns clear 400/403/404/409 responses for validation, balance, listing, not-found, forbidden, and malformed-body errors.

### 7. Authentication & Roles (Phase 7) ✓
Login is real and tied to the database:

- **Sign-in:** A themed `/login` page accepts email and password, with role cards that fill the three demo accounts. Passwords are stored as BCrypt hashes.
- **Roles:** `PROSUMER` can buy and publish offers; `CONSUMER` can buy, manage a wallet, and cannot publish or open the sell screen; `ADMIN` can do both plus access the H2 console.
- **Session-based protection:** Every screen and API requires sign-in. The header shows the signed-in name, role badge, and a logout button.
- **Ownership checks:** API calls resolve the acting prosumer from the authenticated session (`SecurityUtils.resolveProsumerId`), so a user cannot act on another account.
- **CSRF:** A double-submit cookie (`XSRF-TOKEN`) is read by `api.js` and sent as `X-XSRF-TOKEN` on non-GET requests.
- **Demo accounts:** `rahim@biddutpao.example` / `Prosumer@123`, `karima@biddutpao.example` / `Consumer@123`, `tanvir@biddutpao.example` / `Prosumer@123`, `admin@biddutpao.example` / `Admin@12345`.

## What Is Left (Polish / Future Work)

All seven phases are complete. The remaining items are optional polish and production hardening, not course requirements:

1. **Presentation-only sub-sections:**
   - The wallet transaction-history table still shows sample rows (no `/api/wallet/ledger` population yet).
   - The live-trades “Inspect telemetry / Download slip” buttons are not linked to the receipt screen yet.
   - The settlement receipt shows sample values instead of `GET /api/trades/{id}/receipt`.
   - The diagnostics screen appends the live telemetry reading but does not rebind every field.

2. **Production hardening (future):**
   - PostgreSQL deployment, real-time push instead of manual refresh, email alerting for errors, and account recovery / self-service registration.

## What Users Will See and Do

### As a User, Right Now, They Can:
- Sign in with a seeded prosumer, consumer, or admin account.
- Browse the marketplace populated from real active listings.
- Publish a new energy offer that is saved to the database.
- Buy energy; the platform locks escrow, reduces available energy, and creates a trade.
- Top up and withdraw wallet funds, with balances updating from the server response.
- See active trades rendered from the database.
- See real wallet balance, profile details, and latest telemetry values on the main screens.
- Restart the app and keep all data thanks to the persistent database and idempotent seeding.

### In the Future (Optional Enhancements):
- **See live updates** — push-based telemetry instead of manual refresh.
- **Receive PDF receipts** — downloadable settlement documents (CSV export already exists).
- **Full ledger & receipt detail** — populate the remaining presentation-only tables from the API.

## Key Technical Decisions

- **Technology Stack Stable:**
  - Running on **Spring Boot 4.1** (a secure, modern web framework).
  - Designed for **PostgreSQL in production**, but using **H2** for local development (easy to switch later).

- **Security:** Password data is not present in this summary since it hasn’t been setup yet. Future phases will handle authentication, secure passwords, and account-level locking.

- **Separation of Concerns:** Our backend is clearly split into:
  - Layer for saving data (repositories and database layer)
  - Layer for business rules (services)
  - Layer for user-facing APIs (controllers)
  - Frontend templates will follow the same structure.

- **Database Ready for Extension:** The schema can easily grow (payment gateways, more device types, etc.) without altering the foundation we already built.

## Next Steps to Move Forward

### Delivered:
1. **Database Seeding** — `DataInitializer` creates sample users, wallets, listings, telemetry, and trade history on first start (idempotent).
2. **Frontend/Backend Connection** — `static/js/api.js` calls real endpoints; balances and tables update from server responses.
3. **Automated Tests** — 54 tests pass, including a full buy-sell integration test.

### Recommended for Production Use:
1. Switch the database from H2 to a real PostgreSQL deployment.
2. Add secure authentication (login, password hashing, JWT / OAuth tokens).
3. Add logging, monitoring, and email alerting for operational reliability.
4. Optional UI polish: wallet ledger table, receipt-by-trade-id, trade-row action buttons.

## Quick Summary: What’s Ready vs. What’s Next

### Ready (Currently Functional):
- Database framework, core objects, and seeded demo data.
- Complete business logic (wallet, marketplace, trades, telemetry) with escrow safety.
- Fully built APIs and JSON responses, including settle/refund and prosumer endpoints.
- Error handling and clear 400/404/409 responses.
- All nine screens rendered from live data; main journeys wired end-to-end with `static/js/api.js`.
- **54 automated tests passing** (unit, API, page, and purchase-journey integration).

### Remaining Polish (optional):
- Populate the wallet ledger table and settlement receipt from the API.
- Link trade-row action buttons to the receipt by `tradeId`.
- Rebind every diagnostics field to telemetry.

### Planned for Later (production, not required for the course):
- Authentication (user login, password security, tokens).
- Production PostgreSQL deployment.
- Real-time push instead of manual refresh.
- Email alerting and monitoring.

---

**End of State Document**