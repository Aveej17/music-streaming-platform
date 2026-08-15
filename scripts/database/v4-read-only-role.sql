-- Run this once on the PRIMARY as the owner of the musicstreaming database.
-- Physical PostgreSQL replication carries roles and grants to the replica.
--
-- Usage example:
-- psql -h localhost -p 5432 -U postgres -d musicstreaming \
--   -v read_password='replace-with-a-secret' -f scripts/database/v4-read-only-role.sql

\if :{?read_password}
\else
\echo 'Provide a password with -v read_password=...'
\quit
\endif

DO $create_role$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'music_readonly') THEN
        CREATE ROLE music_readonly LOGIN;
    END IF;
END
$create_role$;

ALTER ROLE music_readonly PASSWORD :'read_password';
ALTER ROLE music_readonly SET default_transaction_read_only = on;

GRANT CONNECT ON DATABASE musicstreaming TO music_readonly;
GRANT USAGE ON SCHEMA public TO music_readonly;
GRANT SELECT ON ALL TABLES IN SCHEMA public TO music_readonly;

-- Run this as the role that creates future application tables.
ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT SELECT ON TABLES TO music_readonly;

-- Verification: this must return 'on'.
-- SHOW default_transaction_read_only;
