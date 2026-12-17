-- NO LOCK: the bug.
--
-- The script plays one request: read the balance, work for 10 seconds, take 80 if there is enough.
-- Run it in two terminals at once to get two requests on the same Account.
--
-- Isolation level: read committed (the Postgres default).
-- What happens: both read 100, both are approved, the Account ends at -60.
-- Why: B decides on a balance that A changes before B writes.
--
-- Run from household-wallet/, after reset.sql:
--   docker compose exec -T postgres psql -q -U wallet -d playground < playground/no-lock.sql

\set ON_ERROR_STOP on
\pset tuples_only on

BEGIN;

SELECT sum(amount) AS balance FROM entry WHERE account_id = 1 \gset
\echo 'I read a balance of' :balance

\echo 'Working for 10 seconds... start the other terminal now'
SELECT pg_sleep(10) \g /dev/null

SELECT :balance >= 80 AS enough \gset
\if :enough
  INSERT INTO entry (account_id, amount) VALUES (1, -80);
  COMMIT;
  \echo 'APPROVED'
\else
  ROLLBACK;
  \echo 'REJECTED'
\endif

SELECT sum(amount) AS balance FROM entry WHERE account_id = 1 \gset
\echo 'Balance in the database now:' :balance
