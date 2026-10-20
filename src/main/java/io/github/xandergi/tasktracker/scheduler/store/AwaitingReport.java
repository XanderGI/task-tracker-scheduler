package io.github.xandergi.tasktracker.scheduler.store;

import java.time.Instant;

public record AwaitingReport(
        String email,
        Instant createdAt
) {
}