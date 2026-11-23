-- Biddut Pao — baseline schema (Phase 1 contract, fleshed out in Phase 2)
-- PostgreSQL dialect. Dev profile uses Hibernate ddl-auto=update instead.

CREATE TABLE prosumer (
    id                   BIGSERIAL PRIMARY KEY,
    full_name            VARCHAR(120)  NOT NULL,
    email                VARCHAR(160),
    node_id              VARCHAR(40),
    grid_node            VARCHAR(120),
    feeder_line          VARCHAR(120),
    solar_capacity_kw    NUMERIC(12,3),
    battery_capacity_kwh NUMERIC(12,3),
    current_surplus_kwh  NUMERIC(12,3),
    created_at           TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE TABLE wallet (
    id                BIGSERIAL PRIMARY KEY,
    prosumer_id       BIGINT        NOT NULL UNIQUE REFERENCES prosumer (id),
    available_balance NUMERIC(19,4) NOT NULL DEFAULT 0,
    locked_escrow     NUMERIC(19,4) NOT NULL DEFAULT 0,
    version           BIGINT        NOT NULL DEFAULT 0,
    updated_at        TIMESTAMPTZ
);

CREATE TABLE ledger_entry (
    id           BIGSERIAL PRIMARY KEY,
    wallet_id    BIGINT        NOT NULL REFERENCES wallet (id),
    type         VARCHAR(30)   NOT NULL,
    amount       NUMERIC(19,4) NOT NULL,
    reference_id VARCHAR(80),
    description  VARCHAR(255),
    created_at   TIMESTAMPTZ   NOT NULL DEFAULT now()
);
CREATE INDEX idx_ledger_wallet_created ON ledger_entry (wallet_id, created_at);

CREATE TABLE energy_listing (
    id            BIGSERIAL PRIMARY KEY,
    seller_id     BIGINT        NOT NULL REFERENCES prosumer (id),
    source        VARCHAR(30)   NOT NULL,
    total_kwh     NUMERIC(12,3) NOT NULL,
    available_kwh NUMERIC(12,3) NOT NULL,
    unit_tariff   NUMERIC(12,4) NOT NULL,
    start_time    TIME,
    end_time      TIME,
    status        VARCHAR(20)   NOT NULL,
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT now()
);
CREATE INDEX idx_listing_status ON energy_listing (status);

CREATE TABLE trade (
    id               BIGSERIAL PRIMARY KEY,
    trade_code       VARCHAR(40)   NOT NULL UNIQUE,
    buyer_id         BIGINT        NOT NULL REFERENCES prosumer (id),
    seller_id        BIGINT        NOT NULL REFERENCES prosumer (id),
    listing_id       BIGINT        REFERENCES energy_listing (id),
    quantity_kwh     NUMERIC(12,3) NOT NULL,
    unit_tariff      NUMERIC(12,4) NOT NULL,
    total_amount     NUMERIC(19,4) NOT NULL,
    status           VARCHAR(20)   NOT NULL,
    transaction_hash VARCHAR(128),
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT now(),
    settled_at       TIMESTAMPTZ
);
CREATE INDEX idx_trade_buyer  ON trade (buyer_id, created_at);
CREATE INDEX idx_trade_seller ON trade (seller_id, created_at);

CREATE TABLE node_telemetry (
    id             BIGSERIAL PRIMARY KEY,
    node_id        VARCHAR(40)   NOT NULL,
    bus_voltage    NUMERIC(12,3),
    current_amps   NUMERIC(12,3),
    active_kw      NUMERIC(12,3),
    grid_frequency NUMERIC(12,3),
    sync_percent   NUMERIC(12,3),
    recorded_at    TIMESTAMPTZ   NOT NULL DEFAULT now()
);
CREATE INDEX idx_telemetry_node_time ON node_telemetry (node_id, recorded_at DESC);
