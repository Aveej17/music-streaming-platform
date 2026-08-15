package com.jeeva.musicstreaming.database.routing.resilience;

import lombok.Getter;
import lombok.Setter;

import java.time.Duration;

@Getter
@Setter
public class ReplicaCircuitBreakerProperties {

    private int failureThreshold = 3;
    private Duration openDuration = Duration.ofSeconds(30);
}
