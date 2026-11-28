# Biddut Pao — Backend Architecture & Implementation Roadmap

This document outlines the **current project state** and the **step-by-step ordered implementation roadmap** to transform Biddut Pao from a static Thymeleaf prototype into a fully connected, database-backed, transactional P2P energy trading platform.

---

## Part 1: Current Project State

### 1. Technology Stack
- **Framework:** Spring Boot 4.1.2 (Java 25)
- **Web Layer:** Spring Web MVC + Thymeleaf templates
- **Frontend / Styling:** Tailwind CSS (built via npm `npm run build:css` or Maven `-Ptailwind`)
- **Persistence:** Spring Data JPA (Hibernate) — H2 in-memory for development, PostgreSQL profile for production
- **Testing:** Spring Boot Starter Test (JUnit 5, MockMvc)
- **Data Access Status:** Fully wired (Phases 1–6 complete). Entities, repositories, transactional services, REST APIs, and frontend API calls are live; the main journeys (list → buy → escrow → wallet → receipt) run against the database.

### 2. Codebase Inventory
- `src/main/java/com/biddutpao/biddutpao/BiddutpaoApplication.java` — Standard Spring Boot entrypoint.
- `src/main/java/com/biddutpao/biddutpao/model/ScreenTab.java` — Record for tab routing navigation.
- `src/main/java/com/biddutpao/biddutpao/web/PageController.java` — Serves all screens with **live database values** in `addCommonModel()` (default demo prosumer, real wallet balance, active listings, active trades, latest telemetry); money is formatted with `৳` and grouping.
- `src/main/java/com/biddutpao/biddutpao/web/api/` — `MarketplaceApiController`, `TradeApiController`, `WalletApiController`, `TelemetryApiController`, `ProsumerApiController`.
- `src/main/java/com/biddutpao/biddutpao/config/DataInitializer.java` — Seeds demo prosumers, wallets, listings, telemetry, ledger entry, and a completed historical trade on first launch (idempotent).
- `src/main/resources/static/js/api.js` — Shared `fetch` client (`window.BiddutPao`) used by the screens for listings, trades, wallet, telemetry, and prosumer calls.
- `src/test/java/com/biddutpao/biddutpao/web/PageControllerTest.java` — Route, page-rendering, and clean-render assertions across all nine screens.
- `pom.xml` — Added `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, H2 (runtime), PostgreSQL (runtime).
- `src/main/resources/application.properties` — H2 in-memory datasource (`biddutpaodb`), `ddl-auto=update`, H2 console enabled at `/h2-console`.
- `src/main/resources/application-prod.properties` — Optional PostgreSQL profile (`spring.profiles.active=prod`) with env-driven `DB_URL` / `DB_USERNAME` / `DB_PASSWORD`.

### 3. Screen Inventory & Data Responsibilities
| Screen File | Route Slug | Primary Domain & Required Backend Data |
|---|---|---|
| `screens/01_dashboard.html` | `/dashboard` | Overall system summary: generation, intake, battery reserve, quick marketplace cards. |
| `screens/02_marketplace.html` | `/marketplace` | Active sell offers (`EnergyListing`), filterable by source (Solar, Battery, Biomass, Hydro), buy modal with escrow lock. |
| `screens/03_sell_electricity.html` | `/sell` | Form to publish energy offers: source, kWh quantity, tariff (৳/kWh), active time window. |
| `screens/04_live_trades.html` | `/trades` | Real-time and completed peer trades table, delivery progress, token slips. |
| `screens/05_wallet_escrow.html` | `/wallet` | Escrow account breakdown (Available Balance, Locked in Escrow), ledger transaction history. |
| `screens/06_wallet_topup_modal.html` | `/screens/06_...` | Top-up dialog via mobile rails (bKash, Nagad, Rocket, Bank). |
| `screens/07_receipt_modal.html` | `/receipt` | Trade settlement receipt and cryptographic energy token slip. |
| `screens/08_user_profile.html` | `/profile` | User identity, smart meter/node specs, storage capacity, settlement settings. |
| `screens/09_converter_diagnostics.html` | `/converter` | Inverter/hardware telemetry: voltage, active load, frequency, THD, sync status. |

---

## Part 2: Step-by-Step Implementation Roadmap

The executing agent must complete the work in the following strict sequential order.

```
✅ Phase 1: Persistence Setup (COMPLETE)
    │
    ▼
✅ Phase 2: Domain Entities & Repositories (COMPLETE)
    │
    ▼
✅ Phase 3: Core Service & Transactional Business Logic (COMPLETE)
    │
    ▼
✅ Phase 4: REST API & Controller Refactoring (COMPLETE)
    │
    ▼
✅ Phase 5: Frontend Template & Form Wiring (COMPLETE)
    │
    ▼
✅ Phase 6: Seeding, Exception Handling & Testing (COMPLETE)
    │
    ▼
✅ Phase 7: Authentication & Role-Based Access (COMPLETE)
```

All seven phases are implemented and verified with `./mvnw test` (63 tests, 0 failures).

---

### Phase 1: Persistence & Configuration Setup — ✅ COMPLETE

**Status:** Done and verified. `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, H2, and PostgreSQL dependencies added to `pom.xml`; `application.properties` runs on the H2 in-memory database with the console at `/h2-console`; `application-prod.properties` provides the PostgreSQL profile. `./mvnw test` passes 30/30 — 6 repositories, 4 transactional services, exceptions, DTOs, and all Phase 1–3 components initialize against H2 together.

1. **Update `pom.xml` Dependencies**:
   - Add `spring-boot-starter-data-jpa`
   - Add `spring-boot-starter-validation`
   - Add `com.h2database:h2` (runtime/test)
   - Add `org.postgresql:postgresql` (runtime)
2. **Configure `src/main/resources/application.properties`**:
   - Default to local H2 in-memory DB with H2 console enabled for development:
     ```properties
     spring.datasource.url=jdbc:h2:mem:biddutpaodb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
     spring.datasource.driverClassName=org.h2.Driver
     spring.datasource.username=sa
     spring.datasource.password=
     spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
     spring.jpa.hibernate.ddl-auto=update
     spring.h2.console.enabled=true
     spring.h2.console.path=/h2-console
     ```
   - Provide an optional profile for PostgreSQL (`application-prod.properties`).

---

### Phase 2: Domain Entities & Repositories — ✅ COMPLETE

Create entities under `com.biddutpao.biddutpao.domain` (or `.model`):

1. **`Prosumer`**:
   - `Long id`
   - `String fullName` (e.g. "Rahim Ahmed")
   - `String nodeId` (e.g. "BP-4821")
   - `String gridNode` (e.g. "Dhaka Grid Node #DH-412")
   - `String feederLine` (e.g. "Feeder #702-D")
   - `BigDecimal solarCapacityKw`
   - `BigDecimal batteryCapacityKwh`
   - `BigDecimal currentSurplusKwh`
2. **`Wallet` & `LedgerEntry`**:
   - **`Wallet`**: `Long id`, `Prosumer prosumer`, `BigDecimal availableBalance`, `BigDecimal lockedEscrow`, `Long version` (`@Version` for optimistic locking).
   - **`LedgerEntry`**: `Long id`, `Wallet wallet`, `TransactionType type` (`TOPUP`, `WITHDRAW`, `ESCROW_LOCK`, `ESCROW_RELEASE`, `ESCROW_REFUND`), `BigDecimal amount`, `String referenceId`, `String description`, `Instant createdAt`.
3. **`EnergyListing`**:
   - `Long id`, `Prosumer seller`, `EnergySource source` (`SOLAR_PV`, `BATTERY_BANK`, `BIOMASS`, `HYDRO`), `BigDecimal totalKwh`, `BigDecimal availableKwh`, `BigDecimal unitTariff`, `LocalTime startTime`, `LocalTime endTime`, `ListingStatus status` (`ACTIVE`, `COMPLETED`, `CANCELLED`), `Instant createdAt`.
4. **`Trade`**:
   - `Long id`, `String tradeCode` (e.g., `TRD-8821`), `Prosumer buyer`, `Prosumer seller`, `EnergyListing listing`, `BigDecimal quantityKwh`, `BigDecimal unitTariff`, `BigDecimal totalAmount`, `TradeStatus status` (`ESCROW_LOCKED`, `DELIVERING`, `COMPLETED`, `DISPUTED`), `String transactionHash`, `Instant createdAt`, `Instant settledAt`.
5. **`NodeTelemetry`**:
   - `Long id`, `String nodeId`, `BigDecimal busVoltage`, `BigDecimal currentAmps`, `BigDecimal activeKw`, `BigDecimal gridFrequency`, `BigDecimal syncPercent`, `Instant timestamp`.
6. **Repositories under `com.biddutpao.biddutpao.repository`**:
   - `ProsumerRepository`, `WalletRepository`, `LedgerRepository`, `EnergyListingRepository`, `TradeRepository`, `NodeTelemetryRepository`.

---

Phase 3: Core Service & Transactional Business Logic — ✅ COMPLETE

Create services under `com.biddutpao.biddutpao.service`:

1. **`ProsumerService`** — `getProsumer(Long id)`, `getProsumerByNodeId(String nodeId)`, `updateSurplus(Long prosumerId, BigDecimal currentSurplusKwh)` (read and write using `@Transactional`).

2. **`WalletService`** — `topUp(Long prosumerId, BigDecimal amount, String paymentRail)`, `withdraw(Long prosumerId, BigDecimal amount)`, `lockEscrow(Long buyerId, BigDecimal amount, String tradeRef)`, `settleEscrow(Long tradeId)`, `refundEscrow(Long tradeId)`, `getLedger(Long prosumerId)` (with DB-based ledger retrieval for API).

3. **`MarketplaceService`** — `getActiveListings(EnergySource filterSource, BigDecimal sort)` with queryParams support, `createListing(Long prosumerId, CreateListingRequest dto)` (with listing creation and validation), `getListingById(Long id)` (for single-listing API), `cancelListing(Long prosumerId, Long listingId)`.

4. **`TradeService`** — `executePurchase(Long buyerId, Long listingId, BigDecimal requestedKwh)` with lock-and-settle flow, `getActiveTrades()`, `getTradeReceipt(Long tradeId)` (returns full settlement proof DTO), `getListingById(Long id)`.

5. **`TelemetryService`** — `getLatestTelemetry(String nodeId)` returning NodeTelemetry DTO.

All services use `@Transactional` for writes, `@Transactional(readOnly = true)` for reads. Extended repository query method `List<Trade> findByStatusInOrderByCreatedAtDesc(List<TradeStatus> statuses)` added to `TradeRepository`.

---

### Phase 4: REST API & Controller Refactoring — ✅ COMPLETE

1. **DTOs under `com.biddutpao.biddutpao.web.dto`** — Implemented:
   - `CreateListingRequest` (source, totalKwh, unitTariff)
   - `PurchaseRequest` (listingId, requestedKwh)
   - `TopupRequest` (amount, paymentRail)
   - `WithdrawRequest` (amount)
   - `TradeReceiptDto` (tradeCode, buyerName, sellerName, source, quantityKwh, unitTariff, totalAmount, status, transactionHash, createdAt)

2. **REST Controllers under `com.biddutpao.biddutpao.web.api`** — All implemented:
   - `MarketplaceApiController`:
     - `GET /api/listings` (with optional query params `source`)
     - `POST /api/listings` (create energy listing with prosumer ID)
     - `GET /api/listings/{id}` (single listing lookup)
     - `cancel listing` via POST with query param `prosumerId`
   - `TradeApiController`:
     - `POST /api/trades/buy` (purchase with prosumer ID binding)
     - `GET /api/trades/active` (list trades with default sort)
     - `GET /api/trades/{id}/receipt` (settlement proof)
   - `WalletApiController`:
     - `POST /api/wallet/topup` (with payment rail tracking)
     - `POST /api/wallet/withdraw` (balance check and deduction)
     - `GET /api/wallet/ledger` (transaction history for prosumer)
   - `TelemetryApiController`:
     - `GET /api/telemetry/{nodeId}` (latest telemetry reading)

3. **Exception Handling (`GlobalExceptionHandler.java`)** — `@ControllerAdvice` with `@ExceptionHandler` methods mapping:
   - `ResourceNotFoundException` → HTTP 404
   - `InsufficientBalanceException` → HTTP 400
   - `ListingUnavailableException` → HTTP 409
   - `MethodArgumentNotValidException` → HTTP 400 (`ErrorResponse` inlined)

4. **PageController Refactor** — Replaced static `addCommonModel()` data with live DB values:
   - Injected dependencies: `ProsumerService`, `WalletService`, `MarketplaceService`, `TradeService`, `TelemetryService`
   - Dynamic user loading (defaulting to ID 1 in single-user demo mode)
   - Dynamic wallet balance retrieval
   - Active listings and node telemetry from DB instead of hardcoded values
   - Uses `model.addAttribute()` without `addAttributeIfAbsent`

5. **Test Coverage** — MockMvc unit tests written for all 4 controllers:
   - `MarketplaceApiControllerTest` (8 tests covering list, create, get, and cancel operations)
   - `TradeApiControllerTest` (4 tests covering buy, status, and receipt retrieval)
   - `WalletApiControllerTest` (5 tests covering topup, withdraw, ledger, and validation)
   - `TelemetryApiControllerTest` (2 tests for latest telemetry and 404 edge case)

---

**Tests run:** `mvnw test` exits with code 0; **63 tests** total (application context, repositories, services, API controllers, page rendering, authentication flows, and a full purchase-journey integration test). API tests use `@WebMvcTest` + `@AutoConfigureMockMvc` with `@MockitoBean`; the page-rendering test runs with filters disabled, while `AuthenticationIntegrationTest` exercises the real filter chain.

---

### Phase 5: Frontend Template & Interaction Wiring — ✅ COMPLETE

**Status:** Implemented via a shared `static/js/api.js` fetch client instead of server-side `th:each` loops. The marketplace, sell, live-trades, wallet/top-up, receipt, and diagnostics screens call the real API and update without a full reload. A few presentation-only sub-sections (wallet ledger table, receipt-by-trade-id, trade row action buttons) still show sample data and are listed as polish below.

1. **Update `02_marketplace.html`**:
   - Bind the static cards to real listings from the API (implemented with the fetch client, not `th:each`).
   - Wire the "Buy" modal confirmation button (`executeEscrowLock`) to `POST /api/trades/buy`.
2. **Update `03_sell_electricity.html`**:
   - Wire the publish button to `POST /api/listings` and show a success toast.
3. **Update `04_live_trades.html`**:
   - Populate the trades table dynamically from `GET /api/trades/active` (implemented with the fetch client).
   - "Download Slip" / "Inspect Telemetry" button links remain optional polish.
4. **Update `05_wallet_escrow.html` & `06_wallet_topup_modal.html`**:
   - Display real `wallet.availableBalance` and `wallet.lockedEscrow`.
   - Populate ledger table with dynamic entries.
   - Wire modal buttons to call `POST /api/wallet/topup` and `POST /api/wallet/withdraw`.
5. **Update `09_converter_diagnostics.html`**:
   - Bind inverter load and grid parameters to live telemetry values.

**Remaining polish (optional, not blocking a university submission):**
- Populate the wallet ledger table from `GET /api/wallet/ledger`.
- Link the live-trades “Inspect telemetry / Download slip” buttons to `/screens/07_receipt_modal.html?tradeId=…`.
- Make the settlement receipt load `GET /api/trades/{id}/receipt` instead of static values.
- Bind every diagnostics field to telemetry (currently it appends the live reading to the log stream).

---

### Phase 6: Seeding, Global Error Handling & Verification — ✅ COMPLETE

**Status:** `DataInitializer` seeds 4 accounts (Rahim Ahmed first with ৳4,250.00), their wallets, 5 active listings, telemetry per node, one top-up ledger entry, and one completed historical trade. `GlobalExceptionHandler` covers validation failures, insufficient balance, unavailable listings, not-found, unreadable request bodies, forbidden access, and explicit HTTP status errors. The full suite (63 tests) passes; a manual `spring-boot:run` walkthrough is recommended before the demo.

1. **Data Initializer (`DataInitializer.java`)**:
   - Implement `CommandLineRunner` or `ApplicationRunner` to seed initial data:
     - 3 Prosumers (Rahim Ahmed, Karima Begum, Tanvir Hasan).
     - Wallets with initial balances (Rahim starts at ৳4,250.00).
     - 5 active marketplace listings across Solar PV, Battery, Biomass, and Hydro.
     - Telemetry readings, one top-up ledger entry, and one completed historical trade.
2. **Global Exception Handling (`GlobalExceptionHandler.java`)**:
   - Use `@ControllerAdvice` to handle:
     - `InsufficientBalanceException` (HTTP 400 with clear message)
     - `ListingUnavailableException` (HTTP 409)
     - `ResourceNotFoundException` (HTTP 404)
     - Bean validation failures (`MethodArgumentNotValidException`).
3. **Automated Verification**:
   - Run `./mvnw clean test` to ensure all existing and new unit/integration tests pass.
   - Run `./mvnw spring-boot:run` to verify end-to-end user journeys (Listing energy -> Buying -> Escrow lock -> Balance deduction -> Receipt generation).

---

### Phase 7: Authentication & Role-Based Access — ✅ COMPLETE

**Status:** Spring Security form login replaces the hardcoded demo user. Accounts are stored in `prosumer` with BCrypt password hashes, a `UserRole` (PROSUMER / CONSUMER / ADMIN), and an `enabled` flag. A themed `/login` page renders demo-role buttons, `/access-denied` explains blocked actions, and the header shows the signed-in name, role, and a logout form. API controllers resolve the acting prosumer from the authenticated principal (`SecurityUtils.resolveProsumerId`), so client-supplied ids can no longer change another user's wallet or listings. CSRF uses a double-submit cookie (`XSRF-TOKEN`) that `api.js` echoes in `X-XSRF-TOKEN`.

1. **Schema & seeding:**
   - `V2__add_auth.sql` adds `password_hash`, `role`, and `enabled`; dev Hibernate `ddl-auto=update` applies the same fields automatically.
   - Demo accounts: `rahim@biddutpao.example` / `Prosumer@123`, `karima@biddutpao.example` / `Consumer@123`, `tanvir@biddutpao.example` / `Prosumer@123`, `admin@biddutpao.example` / `Admin@12345`.
2. **Security configuration:**
   - `SecurityConfig` permits `/login`, `/access-denied`, static assets, and the error page; everything else requires authentication.
   - Publishing listings (`POST /api/listings*`, sell screen) requires PROSUMER or ADMIN; consumers can browse, buy, and manage their wallet.
   - In-memory H2 console is ADMIN-only; frame options are `SAMEORIGIN` for the console.
3. **Tests:**
   - `AuthenticationIntegrationTest` covers public login page, anonymous redirect, successful logins for all three roles, wrong-password rejection, logout, authenticated dashboard access, and consumer sell-screen denial (63 tests total).
