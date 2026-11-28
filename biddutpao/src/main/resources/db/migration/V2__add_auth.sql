-- Biddut Pao — authentication columns for the prosumer account table.
-- Existing rows default to PROSUMER with no password (cannot log in until activated).

ALTER TABLE prosumer ADD COLUMN password_hash VARCHAR(100);
ALTER TABLE prosumer ADD COLUMN role         VARCHAR(20) NOT NULL DEFAULT 'PROSUMER';
ALTER TABLE prosumer ADD COLUMN enabled      BOOLEAN     NOT NULL DEFAULT TRUE;
