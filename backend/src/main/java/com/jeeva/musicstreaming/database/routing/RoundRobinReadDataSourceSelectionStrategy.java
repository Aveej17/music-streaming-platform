package com.jeeva.musicstreaming.database.routing;

import java.util.concurrent.atomic.AtomicLong;

/** Distributes new read-only transactions evenly between primary and replica. */
public class RoundRobinReadDataSourceSelectionStrategy
        implements ReadDataSourceSelectionStrategy {

    private final AtomicLong nextTarget = new AtomicLong();

    @Override
    public DatabaseRole select() {
        return nextTarget.getAndIncrement() % 2 == 0
                ? DatabaseRole.PRIMARY
                : DatabaseRole.REPLICA;
    }
}
