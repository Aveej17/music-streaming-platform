# Progress - 2026-08-06 (Day-09)

## Objective

Continue evolving the Redis caching layer from a simple Cache-Aside implementation toward a production-grade distributed caching architecture.

---

# Completed

## 1. Refactored Cache Access

Implemented a generic

```java
cacheServic.getOrLoad(...)
```

which encapsulates

- Cache lookup
- Cache miss handling
- Cache population
- Graceful Redis failure fallback

This removed repetitive cache-aside logic from service classes.

---

## 2. Distributed Cache Stampede Prevention

Implemented Redis Distributed Locks.

Flow

```
Request

↓

Cache Miss

↓

Acquire Redis Lock

↓

Double Cache Check

↓

Load From Database

↓

Populate Cache

↓

Release Lock
```

Implemented

- Redis SET NX
- Lock timeout
- Safe unlock
- Double-checked locking

---

## 3. Retry + Exponential Backoff

Implemented retry strategy while waiting for distributed locks.

Features

- Initial retry delay
- Exponential backoff
- Maximum retry delay
- Acquire timeout

Fallback behavior

```
Lock Timeout

↓

Load directly from Database
```

ensuring the application remains available even under heavy contention.

---

## 4. Refresh Ahead

Implemented asynchronous cache refresh before TTL expiry.

Flow

```
Cache Hit

↓

Remaining TTL

↓

Below Threshold

↓

Background Refresh

↓

Cache Updated
```

Implemented

- Background executor
- Refresh deduplication
- Refresh marker
- Non-blocking refresh

---

## 5. Metrics

Integrated Micrometer metrics.

Implemented custom metrics for

### Redis

- cache.redis.hit
- cache.redis.miss
- cache.redis.put
- cache.redis.evict

### Local Cache (Caffeine)

- cache.local.hit
- cache.local.miss
- cache.local.put
- cache.local.evict

### Database

- cache.load
- cache.load.duration

Verified metrics through

```
/actuator/metrics
```

and

```
/actuator/prometheus
```

---

## 6. Local Cache Instrumentation

Added metrics and logging to the Caffeine cache layer.

Separated Redis metrics from Local Cache metrics for better production visibility.

---

## 7. Production Observability Learning

Learned the complete monitoring pipeline

```
Spring Boot

↓

Micrometer

↓

Actuator

↓

Prometheus

↓

Grafana
```

Successfully exposed Prometheus metrics.

---

## 8. Versioned Cache Discussion

Completed implementation of versioned cache keys for Artist.

Learned why

```
artist:{id}:v{version}
```

eliminates stale reads without explicit cache deletion.

Understood that

- old cache entries remain
- old versions become unreachable
- TTL eventually removes them

---

## 9. Pub/Sub Learning

Studied Redis Pub/Sub architecture.

Learned

- Publisher
- Subscriber
- Redis channels
- Persistent TCP connections
- Push-based delivery
- No polling
- No long polling
- Fire-and-forget messaging

Understood Redis internally maintains subscribers for each channel and immediately pushes events over existing TCP connections.

---

## 10. Distributed Cache Invalidation

Studied how Pub/Sub keeps multiple application instances consistent.

Architecture

```
Update

↓

Database

↓

Redis Cache Eviction

↓

Redis Publish

↓

Application Instances

↓

Local Cache Eviction
```

Realized Pub/Sub primarily solves

**L1 (Caffeine) cache invalidation**

rather than Redis cache invalidation.

---

## 11. Failure Scenario Analysis

Explored production failure cases.

Scenario

```
Server-2 loses Redis connection

↓

Misses Pub/Sub event

↓

Returns with stale L1 cache
```

Studied production solutions

- Local cache TTL
- Versioned keys
- Startup cache clear
- Periodic synchronization
- Durable messaging (Kafka)

Important realization

Production systems combine multiple mechanisms rather than relying on a single solution.

---

# Architectural Decisions

## Artist

Uses

- Versioned Keys

Reason

No explicit invalidation required.

---

## Album

Will demonstrate

- Explicit Redis Eviction
- Redis Pub/Sub
- Local Cache Invalidation

Reason

Demonstrates a second production cache invalidation strategy.

---

# Key Learnings

- Cache consistency is harder than cache population.
- Distributed locks prevent cache stampedes but do not solve consistency.
- Refresh-ahead reduces latency spikes caused by cache expiry.
- Metrics are essential for validating cache effectiveness.
- Redis Pub/Sub is a push-based protocol over persistent TCP connections.
- Redis Pub/Sub is not durable messaging.
- Versioned keys eliminate stale reads without deleting cache entries.
- Multi-level caches require distributed invalidation strategies.
- Production systems layer multiple consistency mechanisms (TTL, versioning, Pub/Sub) instead of depending on one.

---

# V2 Progress

- ✅ Redis Integration
- ✅ Cache Aside
- ✅ Generic getOrLoad()
- ✅ Distributed Lock
- ✅ Cache Stampede Prevention
- ✅ Retry + Exponential Backoff
- ✅ Refresh Ahead
- ✅ Multi-Level Cache Foundation
- ✅ Metrics
- ✅ Versioned Keys
- ✅ Entity-Level Cache Invalidation
- 🚧 Redis Pub/Sub Invalidation (Implementation In Progress)

---

# Next Session

Complete

- Redis Pub/Sub implementation
- Local cache invalidation via subscribers

Then begin

**V3 — Event Driven Analytics (Kafka)**

---

# Overall Progress

V2 is approximately **90–95% complete**.

Today's work focused heavily on **production-grade distributed caching concepts**, moving beyond simple Redis integration into topics commonly encountered in large-scale distributed systems.