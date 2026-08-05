## Caching

The application uses Redis as a distributed cache following the Cache-Aside pattern.

Current cached resources:

- Artist Details
- Album Details
- Song Details
- Search Results

Characteristics

- Redis Cloud
- JSON serialization
- 30-minute TTL
- Cache failures never impact application availability; requests automatically fall back to the primary database.