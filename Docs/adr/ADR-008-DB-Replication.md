# V4 — PostgreSQL Primary / Replica Setup


## Goal


Set up a local PostgreSQL Primary + Replica topology for the Music Streaming Platform.


```text
PostgreSQL Primary
localhost:5432
        │
        │ PostgreSQL WAL Streaming
        ▼
PostgreSQL Replica
localhost:5433

The objective is to first prove database replication independently of Spring Boot.

Only after replication is proven should the application be changed to route:

Writes → Primary
Reads  → Replica
1. Existing PostgreSQL Setup

PostgreSQL version:

PostgreSQL 18.1

Existing Primary:

Host: localhost
Port: 5432

Primary data directory:

C:\Program Files\PostgreSQL\18\data

Primary configuration:

C:\Program Files\PostgreSQL\18\data\postgresql.conf

Primary authentication configuration:

C:\Program Files\PostgreSQL\18\data\pg_hba.conf

PostgreSQL binaries:

C:\Program Files\PostgreSQL\18\bin
2. Create Replica Data Directory
mkdir C:\postgres-v4-replica
3. Initialize Replica Cluster

Initially initialize the directory:

& "C:\Program Files\PostgreSQL\18\bin\initdb.exe" `
    -D "C:\postgres-v4-replica"

Important:

This initialized cluster is later removed before creating the actual physical replica.

The actual replica is created from the Primary using pg_basebackup.

4. Verify Primary Replication Settings

Check WAL level:

& "C:\Program Files\PostgreSQL\18\bin\psql.exe" `
    -h localhost `
    -p 5432 `
    -U postgres `
    -c "SHOW wal_level;"

Expected:

replica

Check WAL senders:

& "C:\Program Files\PostgreSQL\18\bin\psql.exe" `
    -h localhost `
    -p 5432 `
    -U postgres `
    -c "SHOW max_wal_senders;"

Expected:

10

Check network listening:

& "C:\Program Files\PostgreSQL\18\bin\psql.exe" `
    -h localhost `
    -p 5432 `
    -U postgres `
    -c "SHOW listen_addresses;"

Expected:

*

These settings were already suitable for replication.

5. Create Dedicated Replication User

Create a dedicated PostgreSQL role for replication:

& "C:\Program Files\PostgreSQL\18\bin\psql.exe" `
    -h localhost `
    -p 5432 `
    -U postgres `
    -c "CREATE ROLE replicator WITH REPLICATION LOGIN PASSWORD 'replicator123';"

Verify:

& "C:\Program Files\PostgreSQL\18\bin\psql.exe" `
    -h localhost `
    -p 5432 `
    -U postgres `
    -c "\du replicator"

Expected:

Role name  | Attributes
-----------+------------
replicator | Replication

The replicator user is specifically for PostgreSQL replication.

It should not be treated as the application's normal database user.

6. Configure pg_hba.conf

Open:

C:\Program Files\PostgreSQL\18\data\pg_hba.conf

Add:

host    replication    replicator    127.0.0.1/32    scram-sha-256

This allows the Replica to connect to the Primary through localhost using the replication role.

Replica
   │
   │ localhost
   ▼
Primary
   │
   ▼
pg_hba.conf
   │
   └── replicator allowed for replication
7. Reload Primary Configuration
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" `
    -h localhost `
    -p 5432 `
    -U postgres `
    -c "SELECT pg_reload_conf();"

Expected:

pg_reload_conf
---------------
t
8. Prepare Replica Directory

Remove the initially created cluster:

Remove-Item -Recurse -Force "C:\postgres-v4-replica\*"

Verify:

Get-ChildItem "C:\postgres-v4-replica"

The directory should be empty.

9. Create Physical Replica Using pg_basebackup

Run:

& "C:\Program Files\PostgreSQL\18\bin\pg_basebackup.exe" `
    -h localhost `
    -p 5432 `
    -U replicator `
    -D "C:\postgres-v4-replica" `
    -Fp `
    -Xs `
    -P `
    -R

Enter the replication password:

replicator123

Successful output looked like:

41364/41364 kB (100%), 1/1 tablespace

Important options:

-Fp

Physical/plain format.

-Xs

Include WAL using streaming.

-P

Show progress.

-R

Configure the new cluster as a standby.

10. Verify Replica Connection Configuration

Because -R was used, PostgreSQL generated:

C:\postgres-v4-replica\postgresql.auto.conf

Check it:

Get-Content "C:\postgres-v4-replica\postgresql.auto.conf"

It should contain something conceptually similar to:

primary_conninfo = 'user=replicator password=... host=localhost port=5432 ...'

This tells the Replica:

Primary host = localhost
Primary port = 5432
Replication user = replicator

Do not manually edit postgresql.auto.conf.

11. Configure Replica Port

Open:

C:\postgres-v4-replica\postgresql.conf

Set:

port = 5433
listen_addresses = '*'

Primary:

5432

Replica:

5433

Using listen_addresses = '*' is acceptable for this local learning environment.

12. Start Replica
& "C:\Program Files\PostgreSQL\18\bin\pg_ctl.exe" `
    -D "C:\postgres-v4-replica" `
    -l "C:\postgres-v4-replica\server.log" `
    start

At this point:

Primary
localhost:5432


Replica
localhost:5433
13. Verify Replica Is in Recovery

Connect to port 5433:

& "C:\Program Files\PostgreSQL\18\bin\psql.exe" `
    -h localhost `
    -p 5433 `
    -U postgres `
    -c "SELECT pg_is_in_recovery();"

Expected:

pg_is_in_recovery
------------------
t

true means this PostgreSQL instance is operating as a standby/replica.

14. Verify Primary Sees the Replica

Run this on the Primary (5432):

SELECT
    client_addr,
    state,
    sync_state,
    replay_lsn
FROM pg_stat_replication;

Expected:

client_addr | state      | sync_state
------------+------------+-----------
::1         | streaming  | async

The important value is:

state = streaming

This proves the Primary is actively streaming WAL to the Replica.

We are using asynchronous replication:

Primary
   │
   │ WAL
   ▼
Replica

with:

sync_state = async
15. Connect to Replica Through pgAdmin

Create a separate pgAdmin server connection.

Host:             localhost
Port:             5433
Maintenance DB:   postgres
Username:         postgres
Password:         <existing postgres password>

Do not confuse the replication credentials:

Username:
replicator

with:

Password:
replicator123

The replicator role was created specifically for replication.

16. Permission Observation

Connecting to the Replica using:

replicator

and running:

SELECT * FROM artists;

resulted in:

ERROR: permission denied for table artists
SQL state: 42501

This is expected.

The replication role:

replicator

exists for:

PostgreSQL physical replication

It is not automatically an application read user.

For database inspection, use the appropriate database role such as:

postgres

For the application later, use a properly scoped application read role.

Do not give the replication role unnecessary application permissions.

17. Prove Data Replication

Connect to the Primary:

localhost:5432

Insert an Artist:

INSERT INTO artists (artist_id, name)
VALUES (
    gen_random_uuid(),
    'Jeeva'
);

Expected:

INSERT 0 1

Then connect to the Replica:

localhost:5433

Run:

SELECT *
FROM artists
WHERE name = 'Jeeva';

The inserted row should appear.

This proves:

Primary :5432
     │
     │ INSERT
     ▼
WAL
     │
     ▼
Replica :5433
     │
     └── SELECT → Jeeva
18. Current V4 Database Architecture

We have successfully built:

                    Music Streaming Database
                              │
                    ┌─────────┴─────────┐
                    │                   │
                    ▼                   ▼
              PostgreSQL           PostgreSQL
                Primary              Replica
               :5432                 :5433
                    │                   ▲
                    │                   │
                    └──── WAL ─────────┘
                         Streaming
                         Async

Database replication is working independently of Spring Boot.

19. What We Have NOT Done Yet

The Spring Boot application is still using its existing database configuration.

We have NOT yet implemented:

Application
     │
     ├── Writes → Primary
     │
     └── Reads  → Replica

We have also NOT yet implemented:

Read/write routing
Replication lag handling
Read-after-write consistency
Replica failure handling
Connection pooling strategy
Circuit breaker
Retry strategy
Multi-primary architecture

These are the next V4 stages.

V4 Progress
Completed
 PostgreSQL Primary identified
 Second PostgreSQL instance created
 Replica data directory created
 wal_level = replica
 max_wal_senders verified
 listen_addresses verified
 Replication user created
 pg_hba.conf configured
 Primary configuration reloaded
 Physical base backup created
 Replica configured on port 5433
 Replica started
 pg_is_in_recovery() verified
 WAL streaming verified
 Primary → Replica data replication verified
Next
Primary + Replica
       ↓
Read / Write Split
       ↓
Application Routing
       ↓
Replication Lag
       ↓
Read-After-Write Consistency
       ↓
Replica Failure
       ↓
Connection Pooling
       ↓
Circuit Breaker
       ↓
Retry Strategy
       ↓
Stable Read Scaling
       ↓
Multi-Primary Study
Key Concept

The important distinction learned so far:

PostgreSQL replication

and:

Application read scaling

are two different problems.

PostgreSQL handles:

Primary
   ↓
WAL
   ↓
Replica

Spring Boot must eventually handle:

Write request
   ↓
Primary


Read request
   ↓
Replica

The database replication layer is now working.