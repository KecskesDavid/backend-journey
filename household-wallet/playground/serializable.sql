-- SERIALIZABLE: fix 2, B fails and has to retry.
--
-- Same request as no-lock.sql, without a lock, but at the strictest isolation level.
-- Run it in two terminals at once, then once more in B as the retry.
--
-- Isolation level: serializable.
-- What happens: both read 100, A is approved, B fails with error 40001.
--               On the retry B reads 20 and is rejected. The Account ends at 20.
-- Why: Postgres sees that B read a balance that A then changed, and cancels B.
-- Watch out: Postgres does not retry for you, the application has to.
--
-- Run from household-wallet/, after reset.sql:
--   docker compose exec -T postgres psql -q -U wallet -d playground < playground/serializable.sql

\set ON_ERROR_STOP on
\set VERBOSITY verbose
\pset tuples_only on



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
