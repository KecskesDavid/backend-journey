-- SETUP: run this once, and again after `docker compose down -v`.
--
-- Two tables for the experiments, in their own database so the real "wallet" one stays clean.
--
-- Run from household-wallet/:
--   docker compose exec postgres createdb -U wallet playground
--   docker compose exec -T postgres psql -q -U wallet -d playground < playground/setup.sql

CREATE TABLE account (
    id   int PRIMARY KEY,
    name text NOT NULL
);

CREATE TABLE entry (
    id         int GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_id int NOT NULL REFERENCES account,
    amount     int NOT NULL
);

INSERT INTO account VALUES (1, 'Groceries'), (2, 'Holiday');
\echo 'Tables created, now run reset.sql'
