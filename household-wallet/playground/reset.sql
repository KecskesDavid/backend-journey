-- RESET: run this before each experiment.
--
-- Puts Account 1 back to a balance of 100.
-- The balance is not stored anywhere: it is the sum of the Account's rows in "entry".
--
-- Experiments: no-lock.sql, lock.sql, serializable.sql
-- Run from household-wallet/:
--   docker compose exec -T postgres psql -q -U wallet -d playground < playground/reset.sql

TRUNCATE entry;
INSERT INTO entry (account_id, amount) VALUES (1, 100);
\echo 'Account 1 has 100'
