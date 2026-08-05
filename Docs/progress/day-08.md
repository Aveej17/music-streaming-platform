# Progress - 2026-08-05 (Day-08)

## Goal
Introduce Redis as the application's distributed cache and implement the first Cache-Aside flow.

---

## Completed

### Redis Infrastructure

- Added Spring Data Redis dependency.
- Configured RedisTemplate<String, String>.
- Implemented RedisCacheService.
- Introduced CacheService abstraction.
- Added CacheException.
- Configured JSON serialization using Jackson.
- Added Redis connection logging during application startup.
- Connected application to Redis Cloud instance.

---

### Cache Architecture

Implemented Cache-Aside pattern.

Current flow:

1. Generate cache key.
2. Attempt to load object from Redis.
3. On cache hit:
    - Return cached response.
4. On cache miss:
    - Load from database.
    - Serialize response.
    - Store in Redis with TTL.
    - Return response.

---

### Cached Endpoint

Implemented caching for:

GET /api/v1/catalog/artists/{artistId}

TTL:
- 30 minutes

Cache Key:

artist:details:{artistId}

---

### Logging

Added logs for

- Cache Hit
- Cache Miss
- Cache Put
- Cache Eviction
- Redis failures

Redis failures gracefully fall back to the database.

---

### Refactoring

CatalogQueryService now delegates Artist Details retrieval through CacheService instead of directly querying the database.

Business logic remains unchanged.

---

## Challenges Faced

- Spring Boot 4.x dependency incompatibilities.
- Jackson auto-configuration issues.
- ObjectMapper bean resolution failures.
- Deprecated Redis serializer APIs.
- Multiple dependency conflicts while experimenting with Spring Boot 4.

Decision:
- Reverted to Spring Boot 3.5.x for stability.
- Will revisit Spring Boot 4 after ecosystem maturity.

---

## Next Steps

Implement Cache-Aside for:

- GET /catalog/search
- GET /catalog/albums/{albumId}
- GET /catalog/songs/{songId}

Skip pageable endpoints for now.

Reason:
Caching Page<T> requires generic type-safe deserialization and a richer CacheService API.

Future improvement:

- CacheService.getOrLoad(...)
- Generic deserialization using TypeReference / JavaType
- Automatic cache loading
- Automatic cache population