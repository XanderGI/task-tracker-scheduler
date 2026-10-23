package io.github.xandergi.tasktracker.scheduler.store;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface AwaitingReportStore {

    void register(UUID requestId, String email);

    Optional<AwaitingReport> take(UUID requestId);

    Map<UUID, AwaitingReport> takeExpired(Duration timeout);
}