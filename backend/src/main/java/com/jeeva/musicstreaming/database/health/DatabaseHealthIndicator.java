package com.jeeva.musicstreaming.database.health;

import com.jeeva.musicstreaming.database.routing.DatabaseRole;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseHealthIndicator implements HealthIndicator {

    private final DataSource dataSource;
    private final DatabaseRole role;
    private final boolean expectedRecoveryMode;

    public DatabaseHealthIndicator(
            DataSource dataSource,
            DatabaseRole role,
            boolean expectedRecoveryMode) {
        this.dataSource = dataSource;
        this.role = role;
        this.expectedRecoveryMode = expectedRecoveryMode;
    }

    @Override
    public Health health() {
        long startedAtNanos = System.nanoTime();
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT pg_is_in_recovery()")) {

            resultSet.next();
            boolean inRecovery = resultSet.getBoolean(1);
            long latencyMs = (System.nanoTime() - startedAtNanos) / 1_000_000;
            if (inRecovery != expectedRecoveryMode) {
                return Health.outOfService()
                        .withDetail("databaseRole", role)
                        .withDetail("inRecovery", inRecovery)
                        .withDetail("expectedRecovery", expectedRecoveryMode)
                        .withDetail("latencyMs", latencyMs)
                        .build();
            }

            return Health.up()
                    .withDetail("databaseRole", role)
                    .withDetail("inRecovery", inRecovery)
                    .withDetail("latencyMs", latencyMs)
                    .build();
        } catch (SQLException exception) {
            return Health.down(exception)
                    .withDetail("databaseRole", role)
                    .build();
        }
    }
}
