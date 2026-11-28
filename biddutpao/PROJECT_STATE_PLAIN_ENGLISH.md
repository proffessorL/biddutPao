# Biddut Pao — Where the Project Stands Today

## What Biddut Pao is

Biddut Pao is a platform that lets people with solar panels, batteries, or other energy sources sell their spare electricity directly to their neighbors, instead of only selling it back to the power company. Think of it like a local marketplace for energy: one household lists how much extra power they have and at what price, another household buys it, and the platform handles the payment and delivery tracking.

## Overall status

All six phases are done. The engine and the screens are connected: the main things a user does — browse listings, publish an offer, buy energy, and top up or withdraw money — now run against the real database and update on screen without a full page reload. A few detail sections still show sample values (listed below).

## What is finished and working

### Phase 1 — Setting up the foundation (Done)

Think of this as building the plumbing and wiring before any appliances are installed. The project can now connect to a database, store information safely, and remember it even when the app restarts. It works on a test database for development and can be switched to a proper production database when ready.

### Phase 2 — Defining what the app tracks (Done)

We created the digital "forms" the app uses to keep records:

- **People:** name, ID number, which grid they are on, how much solar or battery capacity they have, and how much spare power they currently have.
- **Wallets:** each person's balance, how much money is temporarily held in escrow, and a full history of every money movement (top-ups, payments, refunds).
- **Energy offers:** who is selling, what kind of energy (solar, battery, biomass, hydro), how much is available, the price per unit, and when the offer is active.
- **Trades:** a record of every purchase — buyer, seller, how much energy, the price, whether payment is locked, being delivered, or finished.
- **Equipment readings:** live technical numbers from each home's inverter or smart meter (voltage, current, power, frequency).

All of these connect to each other properly. For example, a trade knows which buyer and seller were involved, and a wallet knows which person it belongs to.

### Phase 3 — The real business rules (Done)

This is where the app starts acting like a marketplace instead of just a list of forms. The following actions now work with real logic and safety checks:

- **Adding money to a wallet** and recording it.
- **Taking money out** — only if there is enough balance.
- **Locking money in escrow** when someone buys energy, so the seller is guaranteed payment.
- **Releasing payment to the seller** once energy is delivered.
- **Refunding money** to the buyer if a trade is cancelled.
- **Creating energy offers** — only if the seller actually has enough spare power to back the offer.
- **Buying energy** — the system checks that the listing is still active, that enough energy is left, and that the buyer can afford it. It locks the payment, reduces the available energy, and creates a trade record.
- **Reading equipment data** — pulling the latest technical reading for any home.

Safety rules are built in: you cannot spend money you don't have, you cannot buy more energy than is listed, and a trade cannot be paid out twice.

## What the screens show now

The main data on the screens comes from the database: the demo user is Rahim Ahmed, the wallet balance is the real seeded ৳4,250.00, the marketplace cards are linked to real listings, and live trades and telemetry are fetched from the backend. A few smaller, presentation-only parts still use sample text — the wallet transaction-history table, the trade-row action buttons, and the settlement receipt detail — and these are optional polish.

## What was completed in the final phases

### Phase 4 — Connecting the engine to the screens (Done)

Web addresses now exist so the screens can ask the backend for real data and send real actions:

- Show real energy offers on the marketplace screen.
- Let someone submit a new energy offer from the sell screen.
- Let someone buy energy from a listing.
- Show real trades on the live trades screen.
- Show real wallet balances and let users top up or withdraw.
- Show real meter readings on the diagnostics screen.

### Phase 5 — Wiring up the buttons and pages (Done)

The actual web pages now call those web addresses. Buying, selling, top-ups, and withdrawals update on screen without a full reload.

### Phase 6 — Starting data, error handling, and final checks (Done)

The app seeds sample people, wallets, listings, and history on first launch, shows friendly error messages instead of crashes, and the full test suite (54 tests) passes end to end.

## The complete journey (works today)

1. A homeowner lists 10 kWh of spare solar energy at ৳9 per unit.
2. A neighbor sees the offer on the marketplace and buys 5 kWh.
3. The platform locks ৳45 in the buyer's escrow.
4. The seller delivers the energy.
5. The platform releases ৳45 to the seller's wallet.
6. Both parties get a digital receipt with a transaction code.

## Bottom line

The engine and the screens are connected (Phases 1–6 complete). A user can list energy, buy energy with escrow protection, and manage their wallet against a real database, and all 54 automated tests pass. Remaining items are optional polish and production features (login, live push updates, PDF receipts) rather than course requirements.
