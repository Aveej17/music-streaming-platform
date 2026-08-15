package com.jeeva.musicstreaming.database.metrics;

import com.jeeva.musicstreaming.database.routing.resilience.ReplicaCircuitBreaker;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;

public class DatabasePoolMetrics {

    public DatabasePoolMetrics(
            MeterRegistry meterRegistry,
            HikariDataSource primaryDataSource,
            HikariDataSource replicaDataSource,
            ReplicaCircuitBreaker replicaCircuitBreaker) {
        bindPoolGauges(meterRegistry, primaryDataSource, "primary");
        bindPoolGauges(meterRegistry, replicaDataSource, "replica");
        Gauge.builder(
                        "music_streaming.database.replica.circuit.state",
                        replicaCircuitBreaker,
                        breaker -> breaker.state().getMetricValue())
                .description("Replica circuit state: closed=0, open=1, half_open=2")
                .register(meterRegistry);
    }

    private void bindPoolGauges(
            MeterRegistry meterRegistry,
            HikariDataSource dataSource,
            String role) {
        registerPoolGauge(meterRegistry, dataSource, role, "active", HikariPoolMXBean::getActiveConnections);
        registerPoolGauge(meterRegistry, dataSource, role, "idle", HikariPoolMXBean::getIdleConnections);
        registerPoolGauge(meterRegistry, dataSource, role, "total", HikariPoolMXBean::getTotalConnections);
        registerPoolGauge(meterRegistry, dataSource, role, "pending", HikariPoolMXBean::getThreadsAwaitingConnection);
    }

    private void registerPoolGauge(
            MeterRegistry meterRegistry,
            HikariDataSource dataSource,
            String role,
            String state,
            PoolMetric metric) {
        Gauge.builder(
                        "music_streaming.database.pool.connections",
                        dataSource,
                        pool -> value(pool, metric))
                .description("Database connection pool connections")
                .tag("role", role)
                .tag("state", state)
                .register(meterRegistry);
    }

    private double value(HikariDataSource dataSource, PoolMetric metric) {
        HikariPoolMXBean pool = dataSource.getHikariPoolMXBean();
        return pool == null ? 0 : metric.get(pool);
    }

    @FunctionalInterface
    private interface PoolMetric {
        int get(HikariPoolMXBean pool);
    }
}
