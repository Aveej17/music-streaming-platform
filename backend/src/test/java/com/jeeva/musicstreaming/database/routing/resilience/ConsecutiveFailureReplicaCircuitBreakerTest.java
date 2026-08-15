package com.jeeva.musicstreaming.database.routing.resilience;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class ConsecutiveFailureReplicaCircuitBreakerTest {

    @Test
    void opensAfterConfiguredFailuresAndAllowsOneRecoveryProbe() {
        MutableClock clock = new MutableClock(Instant.parse("2026-08-16T00:00:00Z"));
        ConsecutiveFailureReplicaCircuitBreaker circuitBreaker = newCircuitBreaker(clock);

        circuitBreaker.recordFailure();
        assertThat(circuitBreaker.allowsRequest()).isTrue();

        circuitBreaker.recordFailure();
        assertThat(circuitBreaker.allowsRequest()).isFalse();

        clock.advance(Duration.ofSeconds(30));
        assertThat(circuitBreaker.allowsRequest()).isTrue();
        assertThat(circuitBreaker.allowsRequest()).isFalse();
    }

    @Test
    void failedRecoveryProbeReopensTheCircuitImmediately() {
        MutableClock clock = new MutableClock(Instant.parse("2026-08-16T00:00:00Z"));
        ConsecutiveFailureReplicaCircuitBreaker circuitBreaker = newCircuitBreaker(clock);

        circuitBreaker.recordFailure();
        circuitBreaker.recordFailure();
        clock.advance(Duration.ofSeconds(30));
        assertThat(circuitBreaker.allowsRequest()).isTrue();

        circuitBreaker.recordFailure();
        assertThat(circuitBreaker.allowsRequest()).isFalse();
    }

    @Test
    void successfulRecoveryProbeClosesTheCircuit() {
        MutableClock clock = new MutableClock(Instant.parse("2026-08-16T00:00:00Z"));
        ConsecutiveFailureReplicaCircuitBreaker circuitBreaker = newCircuitBreaker(clock);

        circuitBreaker.recordFailure();
        circuitBreaker.recordFailure();
        clock.advance(Duration.ofSeconds(30));
        assertThat(circuitBreaker.allowsRequest()).isTrue();

        circuitBreaker.recordSuccess();
        assertThat(circuitBreaker.allowsRequest()).isTrue();
    }

    private ConsecutiveFailureReplicaCircuitBreaker newCircuitBreaker(MutableClock clock) {
        ReplicaCircuitBreakerProperties properties = new ReplicaCircuitBreakerProperties();
        properties.setFailureThreshold(2);
        properties.setOpenDuration(Duration.ofSeconds(30));
        return new ConsecutiveFailureReplicaCircuitBreaker(properties, clock);
    }

    private static class MutableClock extends Clock {
        private Instant instant;

        private MutableClock(Instant instant) {
            this.instant = instant;
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }

        void advance(Duration duration) {
            instant = instant.plus(duration);
        }
    }
}
