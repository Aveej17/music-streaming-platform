# Use Case - V2
# Milestone 2 - Database Load Reduction using Redis

---

# Objective

The objective of V2 is **not** to introduce Redis because it is a popular technology.

The objective is to solve a production problem.

Current architecture

```
React

↓

Spring Boot

↓

PostgreSQL
```

Every read request reaches PostgreSQL.

As traffic increases, PostgreSQL becomes the bottleneck.

The goal of V2 is to introduce a caching layer that significantly reduces database load while maintaining correctness and availability.

---

# Problem Statement

Current flow

```
Request

↓

Spring Boot

↓

PostgreSQL

↓

Response
```

Every request follows the same path.

Examples

- Search
- Artist Details
- Album Details
- Song Details

If one popular song receives

```
10000 Requests
```

then PostgreSQL also receives

```
10000 Queries
```

Most of these queries return identical data.

This is unnecessary work.

---

# Proposed Architecture

```
Request

↓

Spring Boot

↓

Redis

↓

Cache Hit

↓

Response
```

If the data is not available

```
Request

↓

Redis

↓

Cache Miss

↓

PostgreSQL

↓

Populate Redis

↓

Response
```

This follows the **Cache Aside Pattern**.

---

# Scope

This milestone focuses only on reducing read load.

No new user-facing functionality will be introduced.

Existing APIs should continue working exactly as before.

The only difference should be improved performance and reduced database traffic.

---

# Read Strategy

For every read request

```
Client

↓

Redis

↓

Hit

↓

Return
```

If Redis does not contain the data

```
Client

↓

Redis

↓

Miss

↓

PostgreSQL

↓

Populate Redis

↓

Return
```

The client should never notice whether the response came from Redis or PostgreSQL.

---

# Write Strategy

Whenever data changes

```
Admin Request

↓

PostgreSQL

↓

Redis
```

or

```
Admin Request

↓

PostgreSQL

↓

Invalidate Redis
```

Both approaches will be explored and compared.

The objective is to understand the trade-offs between

- Write Through
- Cache Invalidation

---

# Production Scenarios

## Scenario 1
## Cache Hit

```
Request

↓

Redis

↓

Data Found

↓

Response
```

Expected Result

- Fast response
- Zero database query

---

## Scenario 2
## Cache Miss

```
Request

↓

Redis

↓

Not Found

↓

PostgreSQL

↓

Populate Redis

↓

Response
```

Expected Result

The next request should become a cache hit.

---

## Scenario 3
## Cache Expiration

```
Cached Entry

↓

TTL Expired

↓

Removed
```

The following request should rebuild the cache automatically.

---

## Scenario 4
## Cache Warmup

Instead of waiting for users to populate the cache,

frequently accessed data should be loaded during startup.

Example

```
Application Startup

↓

Trending Songs

↓

Redis
```

Expected Result

Popular requests should be cache hits immediately after deployment.

---

## Scenario 5
## Cache Stampede (Thundering Herd)

One of the most important production scenarios.

Suppose

```
Popular Song

↓

Redis Entry Expires

↓

10000 Requests Arrive
```

Without protection

```
10000 Requests

↓

PostgreSQL
```

Redis now causes the database to become overloaded.

This completely defeats the purpose of caching.

The objective is to ensure

```
10000 Requests

↓

Only One Database Query

↓

Remaining Requests Wait
```

Possible techniques to explore

- Distributed Locking
- Single Flight
- Request Coalescing
- Stale While Revalidate

---

## Scenario 6
## Hot Keys

Some songs become significantly more popular than others.

Example

```
One Song

↓

1 Million Requests

↓

One Redis Key
```

Questions to answer

- Can Redis handle the load?
- Does one key become a bottleneck?
- How do production systems deal with hot keys?

---

## Scenario 7
## Redis Failure

Redis should improve the system.

It should never become a dependency that causes outages.

Expected behavior

```
Redis

↓

Unavailable
```

Application should continue functioning.

Fallback

```
Request

↓

Redis

↓

Failure

↓

PostgreSQL

↓

Response
```

Users should continue using the application even though performance may temporarily decrease.

---

# Success Criteria

Before merging this milestone into the main branch, the following conditions should be satisfied.

## Functional

- Redis successfully integrated
- Existing APIs continue working
- Cache Aside pattern implemented
- Automatic cache population
- Cache updates after writes

---

## Reliability

- Graceful Redis fallback
- No application failure when Redis is unavailable
- Correct cache invalidation

---

## Performance

Measure

- Cache Hit Ratio
- Cache Miss Ratio
- Average Response Time
- Database Queries Saved
- PostgreSQL Load Reduction

The improvement should be measurable.

---

## Engineering Outcomes

After completing this milestone, I should understand

- Why caching improves scalability
- Cache Aside Pattern
- Write Through vs Cache Invalidation
- Cache Expiration
- Cache Warmup
- Cache Stampede (Thundering Herd)
- Hot Keys
- Graceful Redis Failure Handling
- Measuring cache effectiveness

---

# Deliverables

At the end of V2, the system should provide

- Faster read operations
- Reduced database load
- Graceful degradation during Redis failures
- Protection against cache stampedes
- Cache warmup support
- Measurable performance improvements

without changing the existing user experience.

The application should behave exactly the same from the user's perspective while becoming significantly stronger from an engineering perspective.