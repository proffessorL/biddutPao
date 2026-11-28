-- Biddut Pao — authentication hardening: unique login identity and lockout tracking.

ALTER TABLE prosumer ADD COLUMN last_login_at  TIMESTAMP;
ALTER TABLE prosumer ADD COLUMN failed_attempts INT NOT NULL DEFAULT 0;
ALTER TABLE prosumer ADD COLUMN locked_until   TIMESTAMP;

CREATE UNIQUE INDEX ux_prosumer_email ON prosumer (email);
