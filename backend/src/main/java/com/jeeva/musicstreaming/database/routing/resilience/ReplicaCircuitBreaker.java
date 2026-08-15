package com.jeeva.musicstreaming.database.routing.resilience;

public interface ReplicaCircuitBreaker {

    boolean allowsRequest();

    void recordSuccess();

    void recordFailure();

    ReplicaCircuitBreakerState state();
}
