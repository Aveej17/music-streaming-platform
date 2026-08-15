package com.jeeva.musicstreaming.database.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.actuate.health.Status;

import java.util.ArrayList;
import java.util.List;

/** Reports read availability when either the primary or replica can serve reads. */
public class ReadDatabaseHealthIndicator implements HealthIndicator {

    private final HealthIndicator primaryHealthIndicator;
    private final HealthIndicator replicaHealthIndicator;

    public ReadDatabaseHealthIndicator(
            HealthIndicator primaryHealthIndicator,
            HealthIndicator replicaHealthIndicator) {
        this.primaryHealthIndicator = primaryHealthIndicator;
        this.replicaHealthIndicator = replicaHealthIndicator;
    }

    @Override
    public Health health() {
        List<String> availableRoles = new ArrayList<>();
        Health primaryHealth = primaryHealthIndicator.health();
        Health replicaHealth = replicaHealthIndicator.health();

        if (Status.UP.equals(primaryHealth.getStatus())) {
            availableRoles.add("PRIMARY");
        }
        if (Status.UP.equals(replicaHealth.getStatus())) {
            availableRoles.add("REPLICA");
        }

        if (availableRoles.isEmpty()) {
            return Health.down()
                    .withDetail("availableReadRoles", availableRoles)
                    .build();
        }

        return Health.up()
                .withDetail("availableReadRoles", availableRoles)
                .build();
    }
}
