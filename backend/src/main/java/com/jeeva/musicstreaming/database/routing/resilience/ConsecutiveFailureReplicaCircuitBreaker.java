package com.jeeva.musicstreaming.database.routing.resilience;

import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

@Slf4j
public class ConsecutiveFailureReplicaCircuitBreaker implements ReplicaCircuitBreaker {

    private final int failureThreshold;
    private final long openDurationMillis;
    private final Clock clock;

    private int consecutiveFailures;
    private Instant openUntil;
    private boolean recoveryProbeInProgress;

    public ConsecutiveFailureReplicaCircuitBreaker(
            ReplicaCircuitBreakerProperties properties) {
        this(properties, Clock.systemUTC());
    }

    ConsecutiveFailureReplicaCircuitBreaker(
            ReplicaCircuitBreakerProperties properties,
            Clock clock) {
        if (properties.getFailureThreshold() < 1) {
            throw new IllegalArgumentException("failureThreshold must be at least 1");
        }
        if (properties.getOpenDuration().toMillis() < 1) {
            throw new IllegalArgumentException("openDuration must be at least one millisecond");
        }
        this.failureThreshold = properties.getFailureThreshold();
        this.openDurationMillis = properties.getOpenDuration().toMillis();
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public synchronized boolean allowsRequest() {
        if (openUntil == null) {
            return true;
        }

        if (clock.instant().isBefore(openUntil)) {
            return false;
        }

        if (recoveryProbeInProgress) {
            return false;
        }

        recoveryProbeInProgress = true;
        return true;
    }

    @Override
    public synchronized void recordSuccess() {
        boolean recovered = openUntil != null || recoveryProbeInProgress;
        consecutiveFailures = 0;
        openUntil = null;
        recoveryProbeInProgress = false;

        if (recovered) {
            log.info("Replica circuit closed after a successful connection probe.");
        }
    }

    @Override
    public synchronized void recordFailure() {
        if (recoveryProbeInProgress) {
            recoveryProbeInProgress = false;
            openCircuit();
            return;
        }

        recoveryProbeInProgress = false;
        consecutiveFailures++;
        if (consecutiveFailures < failureThreshold) {
            return;
        }

        openCircuit();
    }

    @Override
    public synchronized ReplicaCircuitBreakerState state() {
        if (openUntil == null) {
            return ReplicaCircuitBreakerState.CLOSED;
        }
        if (clock.instant().isBefore(openUntil)) {
            return ReplicaCircuitBreakerState.OPEN;
        }
        return ReplicaCircuitBreakerState.HALF_OPEN;
    }

    private void openCircuit() {
        openUntil = clock.instant().plusMillis(openDurationMillis);
        consecutiveFailures = 0;
        log.warn("Replica circuit opened. replica reads are bypassed until={}", openUntil);
    }
}
