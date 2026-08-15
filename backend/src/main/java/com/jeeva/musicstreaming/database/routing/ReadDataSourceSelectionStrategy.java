package com.jeeva.musicstreaming.database.routing;

/** Selects a target database for a new read-only transaction. */
public interface ReadDataSourceSelectionStrategy {

    DatabaseRole select();

    default void recordConnectionSuccess(DatabaseRole role) {
        // Strategies without health state do not need connection feedback.
    }

    default void recordConnectionFailure(DatabaseRole role) {
        // Strategies without health state do not need connection feedback.
    }
}
