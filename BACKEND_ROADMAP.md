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
- **Data Access Status:** Configured (Phase 1 done); domain entities and repositories complete (Phase 2 done) — screens still render hardcoded placeholder data until Phase 5 wiring

### 2. Codebase Inventory
- `src/main/java/com/biddutpao/biddutpao/BiddutpaoApplication.java` — Standard Spring Boot entrypoint.
- `src/main/java/com/biddutpao/biddutpao/model/ScreenTab.java` — Record for tab routing navigation.
- `src/main/java/com/biddutpao/biddutpao/web/PageController.java` — Serves all screens with static placeholder attributes in `addCommonModel()`:
  - Hardcoded prosumer: `Rahim Ahmed`
  - Hardcoded wallet balance: `৳4,250.00`
  - Hardcoded node ID: `BP-4821`
  - Hardcoded telemetry: `230V`, `13.9A`, `3.2kW`, `50.02Hz`, etc.
- `src/test/java/com/biddutpao/biddutpao/web/PageControllerTest.java` — Basic HTTP 200 route assertions.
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
Phase 2: Domain Entities & Repositories
    │
    ▼
Phase 3: Core Service & Transactional Business Logic
    │
    ▼
Phase 4: REST API & Controller Refactoring
    │
    ▼
Phase 5: Frontend Template & Form Wiring
    │
    ▼
Phase 6: Seeding, Exception Handling & Testing
```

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

### Phase 3: Core Service & Business Logic Layer — ✅ COMPLETE

Create services under `com.biddutpao.biddutpao.service`:

1. **`WalletService`**:
   - `@Transactional` `topUp(Long prosumerId, BigDecimal amount, String paymentRail)`: increases available balance and logs ledger entry.
   - `@Transactional` `withdraw(Long prosumerId, BigDecimal amount)`: checks balance, decreases available balance.
   - `@Transactional` `lockEscrow(Long buyerId, BigDecimal amount, String tradeRef)`: deducts from available balance, adds to locked escrow.
   - `@Transactional` `settleEscrow(Long tradeId)`: releases locked buyer escrow, transfers credit to seller's available balance, records fee.
   - `@Transactional` `refundEscrow(Long tradeId)`: returns locked escrow back to buyer.
2. **`MarketplaceService`**:
   - `getActiveListings(EnergySource filterSource, BigDecimal maxPrice)`: returns filtered active listings.
   - `@Transactional` `createListing(Long prosumerId, CreateListingRequest dto)`: validates seller surplus and registers listing.
   - `@Transactional` `cancelListing(Long prosumerId, Long listingId)`: cancels remaining unbought kWh.
3. **`TradeService`**:
   - `@Transactional` `executePurchase(Long buyerId, Long listingId, BigDecimal requestedKwh)`:
     - Lock listing row (`PESSIMISTIC_WRITE` or version check).
     - Verify available kWh and buyer balance.
     - Call `walletService.lockEscrow(...)`.
     - Decrement listing `availableKwh` (mark `COMPLETED` if 0).
     - Create and return `Trade` record with unique crypto-style transaction hash.
   - `getTradeReceipt(Long tradeId)`: returns DTO with full settlement proof.
4. **`TelemetryService`**:
   - `getLatestTelemetry(String nodeId)`: provides live metrics for converter diagnostics.

---

### Phase 4: REST API & Controller Refactoring

1. **DTOs under `com.biddutpao.biddutpao.web.dto`**:
   - `CreateListingRequest`, `PurchaseRequest`, `TopupRequest`, `WithdrawRequest`, `TradeReceiptDto`.
2. **REST Controllers under `com.biddutpao.biddutpao.web.api`**:
   - `MarketplaceApiController`:
     - `GET /api/listings` (query params: `source`, `sort`)
     - `POST /api/listings` (create offer)
   - `TradeApiController`:
     - `POST /api/trades/buy` (purchase energy + lock escrow)
     - `GET /api/trades/active`
     - `GET /api/trades/{id}/receipt`
   - `WalletApiController`:
     - `POST /api/wallet/topup`
     - `POST /api/wallet/withdraw`
     - `GET /api/wallet/ledger`
   - `TelemetryApiController`:
     - `GET /api/telemetry/{nodeId}`
3. **Refactor `PageController.java`**:
   - Inject services (`ProsumerService`, `WalletService`, `MarketplaceService`, `TradeService`, `TelemetryService`).
   - Dynamically load active user (defaulting to Rahim Ahmed ID 1 in single-user demo mode).
   - Inject model variables dynamically based on DB state instead of hardcoded strings.

---

### Phase 5: Frontend Template & Interaction Wiring

1. **Update `02_marketplace.html`**:
   - Replace static cards with Thymeleaf loop (`th:each="listing : ${listings}"`).
   - Wire the "Buy" modal confirmation button (`executeEscrowLock`) to send `fetch('/api/trades/buy')` and update wallet balance dynamically without page reload.
2. **Update `03_sell_electricity.html`**:
   - Wire `#offerForm` submit event to send `POST /api/listings`.
   - On success, redirect to `/marketplace` or display success toast.
3. **Update `04_live_trades.html`**:
   - Populate trades table dynamically with `th:each="trade : ${trades}"`.
   - Wire the "Download Slip" / "Inspect Telemetry" buttons to open `/screens/07_receipt_modal.html?tradeId=...`.
4. **Update `05_wallet_escrow.html` & `06_wallet_topup_modal.html`**:
   - Display real `wallet.availableBalance` and `wallet.lockedEscrow`.
   - Populate ledger table with dynamic entries.
   - Wire modal buttons to call `POST /api/wallet/topup` and `POST /api/wallet/withdraw`.
5. **Update `09_converter_diagnostics.html`**:
   - Bind inverter load and grid parameters to live telemetry values.

---

### Phase 6: Seeding, Global Error Handling & Verification

1. **Data Initializer (`DataInitializer.java`)**:
   - Implement `CommandLineRunner` or `ApplicationRunner` to seed initial data:
     - 2-3 Prosumers (e.g., Rahim Ahmed, Karima Begum, Tanvir Hasan).
     - Wallets with initial balances (e.g., ৳4,250.00).
     - Active marketplace listings across Solar PV and Battery reserves.
     - 4-5 historical completed trades and ledger transactions.
2. **Global Exception Handling (`GlobalExceptionHandler.java`)**:
   - Use `@ControllerAdvice` to handle:
     - `InsufficientBalanceException` (HTTP 400 with clear message)
     - `ListingUnavailableException` (HTTP 409)
     - `ResourceNotFoundException` (HTTP 404)
     - Bean validation failures (`MethodArgumentNotValidException`).
3. **Automated Verification**:
   - Run `./mvnw clean test` to ensure all existing and new unit/integration tests pass.
   - Run `./mvnw spring-boot:run` to verify end-to-end user journeys (Listing energy -> Buying -> Escrow lock -> Balance deduction -> Receipt generation).
