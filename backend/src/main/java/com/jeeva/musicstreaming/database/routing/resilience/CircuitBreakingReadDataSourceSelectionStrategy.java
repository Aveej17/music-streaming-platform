package com.jeeva.musicstreaming.database.routing.resilience;

import com.jeeva.musicstreaming.database.routing.DatabaseRole;
import com.jeeva.musicstreaming.database.routing.ReadDataSourceSelectionStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** Adds replica health awareness to an existing read-selection strategy. */
@Slf4j
@RequiredArgsConstructor
public class CircuitBreakingReadDataSourceSelectionStrategy
        implements ReadDataSourceSelectionStrategy {

    private final ReadDataSourceSelectionStrategy delegate;
    private final ReplicaCircuitBreaker replicaCircuitBreaker;

    @Override
    public DatabaseRole select() {
        DatabaseRole selectedRole = delegate.select();
        if (selectedRole == DatabaseRole.REPLICA && !replicaCircuitBreaker.allowsRequest()) {
            log.debug("Replica circuit is open; selecting PRIMARY for this read transaction.");
            return DatabaseRole.PRIMARY;
        }
        return selectedRole;
    }

    @Override
    public void recordConnectionSuccess(DatabaseRole role) {
        if (role == DatabaseRole.REPLICA) {
            replicaCircuitBreaker.recordSuccess();
        }
    }

    @Override
    public void recordConnectionFailure(DatabaseRole role) {
        if (role == DatabaseRole.REPLICA) {
            replicaCircuitBreaker.recordFailure();
        }
    }
}
