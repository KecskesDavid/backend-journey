-- LOCK: fix 1, B waits.
--
-- Same request as no-lock.sql, but it locks the Account row (SELECT ... FOR UPDATE) before reading the balance.
-- Run it in two terminals at once.
--
-- Isolation level: read committed (the Postgres default).
-- What happens: B waits until A commits, reads 20 and is rejected. The Account ends at 20.
-- Why: B can only read the balance once A is finished.
-- Watch out: it only works if every request takes the lock. A plain SELECT does not wait.
--
-- Run from household-wallet/, after reset.sql:
--   docker compose exec -T postgres psql -q -U wallet -d playground < playground/lock.sql

\set ON_ERROR_STOP on
\pset tuples_only on

BEGIN;

\echo 'Asking for the lock on Account 1...'
SELECT id FROM account WHERE id = 1 FOR UPDATE \g /dev/null
\echo 'Got the lock'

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
