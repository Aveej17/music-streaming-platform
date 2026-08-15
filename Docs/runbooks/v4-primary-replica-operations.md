# V4 Primary / Replica Operations

## Credentials

Create the `music_readonly` role by running
[`v4-read-only-role.sql`](../../scripts/database/v4-read-only-role.sql) against the
Primary. Configure the application with `DB_READ_USERNAME=music_readonly` and a
separate `DB_READ_PASSWORD`. Never use the write account for the replica pool.

The role has `SELECT` privileges and `default_transaction_read_only=on`. It can
safely serve balanced reads from both the Primary and the Replica.

## Health and metrics

The application exposes these endpoints:

- `/actuator/health/primaryDatabase` — physical Primary availability and role.
- `/actuator/health/replicaDatabase` — physical Replica availability and role.
- `/actuator/health/read` — UP when either database can serve reads.
- `/actuator/health/write` — UP only when the Primary can serve writes.
- `/actuator/prometheus` — pool and circuit-breaker metrics.

External PostgreSQL monitoring must scrape the Primary's `pg_stat_replication`
view. Alert when the Replica row disappears, `state` is not `streaming`, or the
reported `replay_lag` exceeds the agreed operational threshold. Do not interpret
a null lag value during an idle system as an outage; use the replication state and
connection presence as well.

The exporter should use a separate monitoring role with only the PostgreSQL
monitoring privileges it requires. It must not reuse either the application write
account or `music_readonly`.

## Manual Primary failover

1. Fence the failed Primary. Do not allow it to rejoin or accept traffic before
   confirming the new topology; this prevents split brain.
2. Keep the application running. It will reject writes with `503` and continue
   serving reads from the healthy Replica.
3. Promote the Replica using the PostgreSQL operational procedure. For the local
   setup, this is `pg_ctl promote -D C:\postgres-v4-replica`.
4. Confirm the promoted server reports `SELECT pg_is_in_recovery(); = false`.
5. Update `DB_URL` to the promoted server and restart the application. The
   existing read-only account can continue serving reads from that server.
6. Rebuild the former Primary as a new Replica from the promoted Primary, then
   update `DB_REPLICA_URL` and restart the application again.

The application never promotes a database or changes its own endpoints.

## Outage verification

Run these checks in a non-production environment after each topology change.

1. Stop the Replica. Confirm writes and reads continue through Primary, the
   replica health component is DOWN, and the Replica circuit opens after three
   failed read connection acquisitions.
2. Restart the Replica. After 30 seconds, confirm one recovery probe is sent and
   a successful connection closes the circuit.
3. Stop or fence the Primary while the Replica remains healthy. Confirm GET/read
   traffic succeeds, `/actuator/health/read` is UP, `/actuator/health/write` is
   DOWN, and POST/PUT requests return `503` with `DATABASE_UNAVAILABLE`.
4. Restore the Primary only through the manual promotion/rebuild process above;
   do not reconnect an old Primary without resynchronizing it.
