package com.jeeva.musicstreaming.database.config;

import com.zaxxer.hikari.HikariDataSource;
import com.jeeva.musicstreaming.database.routing.DatabaseRole;
import com.jeeva.musicstreaming.database.routing.ReadDataSourceSelectionStrategy;
import com.jeeva.musicstreaming.database.routing.ReadWriteRoutingDataSource;
import com.jeeva.musicstreaming.database.routing.RoundRobinReadDataSourceSelectionStrategy;
import com.jeeva.musicstreaming.database.routing.resilience.CircuitBreakingReadDataSourceSelectionStrategy;
import com.jeeva.musicstreaming.database.routing.resilience.ConsecutiveFailureReplicaCircuitBreaker;
import com.jeeva.musicstreaming.database.routing.resilience.ReplicaCircuitBreaker;
import com.jeeva.musicstreaming.database.routing.resilience.ReplicaCircuitBreakerProperties;
import com.jeeva.musicstreaming.database.health.DatabaseHealthIndicator;
import com.jeeva.musicstreaming.database.health.ReadDatabaseHealthIndicator;
import com.jeeva.musicstreaming.database.metrics.DatabasePoolMetrics;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy;
import lombok.extern.slf4j.Slf4j;

import javax.sql.DataSource;
import java.util.Map;

@Configuration
@Slf4j
public class ReadWriteDataSourceConfiguration {

    @Bean
    @ConfigurationProperties("app.database.routing.replica-circuit-breaker")
    public ReplicaCircuitBreakerProperties replicaCircuitBreakerProperties() {
        return new ReplicaCircuitBreakerProperties();
    }

    @Bean
    public ReplicaCircuitBreaker replicaCircuitBreaker(
            ReplicaCircuitBreakerProperties replicaCircuitBreakerProperties) {
        return new ConsecutiveFailureReplicaCircuitBreaker(replicaCircuitBreakerProperties);
    }

    @Bean
    public ReadDataSourceSelectionStrategy readDataSourceSelectionStrategy(
            ReplicaCircuitBreaker replicaCircuitBreaker) {
        return new CircuitBreakingReadDataSourceSelectionStrategy(
                new RoundRobinReadDataSourceSelectionStrategy(),
                replicaCircuitBreaker);
    }

    @Bean
    @ConfigurationProperties("app.datasource.primary")
    public DataSourceProperties primaryDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @ConfigurationProperties("app.datasource.replica")
    public DataSourceProperties replicaDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @ConfigurationProperties("app.datasource.primary.hikari")
    public HikariDataSource primaryDataSource(
            @Qualifier("primaryDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    @Bean
    @ConfigurationProperties("app.datasource.replica.hikari")
    public HikariDataSource replicaDataSource(
            @Qualifier("replicaDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    @Bean
    public DataSource routingDataSource(
            @Qualifier("primaryDataSource") DataSource primaryDataSource,
            @Qualifier("replicaDataSource") DataSource replicaDataSource,
            ReadDataSourceSelectionStrategy readDataSourceSelectionStrategy) {
        ReadWriteRoutingDataSource routingDataSource = new ReadWriteRoutingDataSource(
                readDataSourceSelectionStrategy,
                primaryDataSource,
                replicaDataSource);
        routingDataSource.setDefaultTargetDataSource(primaryDataSource);
        routingDataSource.setTargetDataSources(Map.of(
                DatabaseRole.PRIMARY, primaryDataSource,
                DatabaseRole.REPLICA, replicaDataSource));
        routingDataSource.afterPropertiesSet();

        log.info(
                "Database routing configured. writes=PRIMARY, reads={}, transactionPinning=true",
                readDataSourceSelectionStrategy.getClass().getSimpleName()
        );
        return routingDataSource;
    }

    @Bean
    @Primary
    public DataSource dataSource(@Qualifier("routingDataSource") DataSource routingDataSource) {
        return new LazyConnectionDataSourceProxy(routingDataSource);
    }

    @Bean(name = "primaryDatabaseHealthIndicator")
    public HealthIndicator primaryDatabaseHealthIndicator(
            @Qualifier("primaryDataSource") DataSource primaryDataSource) {
        return new DatabaseHealthIndicator(primaryDataSource, DatabaseRole.PRIMARY, false);
    }

    @Bean(name = "replicaDatabaseHealthIndicator")
    public HealthIndicator replicaDatabaseHealthIndicator(
            @Qualifier("replicaDataSource") DataSource replicaDataSource) {
        return new DatabaseHealthIndicator(replicaDataSource, DatabaseRole.REPLICA, true);
    }

    @Bean(name = "readDatabaseHealthIndicator")
    public HealthIndicator readDatabaseHealthIndicator(
            @Qualifier("primaryDatabaseHealthIndicator") HealthIndicator primaryDatabaseHealthIndicator,
            @Qualifier("replicaDatabaseHealthIndicator") HealthIndicator replicaDatabaseHealthIndicator) {
        return new ReadDatabaseHealthIndicator(
                primaryDatabaseHealthIndicator,
                replicaDatabaseHealthIndicator
        );
    }

    @Bean
    public DatabasePoolMetrics databasePoolMetrics(
            MeterRegistry meterRegistry,
            @Qualifier("primaryDataSource") HikariDataSource primaryDataSource,
            @Qualifier("replicaDataSource") HikariDataSource replicaDataSource,
            ReplicaCircuitBreaker replicaCircuitBreaker) {
        return new DatabasePoolMetrics(
                meterRegistry,
                primaryDataSource,
                replicaDataSource,
                replicaCircuitBreaker
        );
    }
}
