package com.jeeva.musicstreaming.database.routing.resilience;

public enum ReplicaCircuitBreakerState {
    CLOSED(0),
    OPEN(1),
    HALF_OPEN(2);

    private final int metricValue;

    ReplicaCircuitBreakerState(int metricValue) {
        this.metricValue = metricValue;
    }

    public int getMetricValue() {
        return metricValue;
    }
}
