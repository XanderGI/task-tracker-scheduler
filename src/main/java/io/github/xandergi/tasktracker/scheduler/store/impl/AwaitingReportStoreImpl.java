package io.github.xandergi.tasktracker.scheduler.store.impl;

import io.github.xandergi.tasktracker.scheduler.store.AwaitingReport;
import io.github.xandergi.tasktracker.scheduler.store.AwaitingReportStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
@RequiredArgsConstructor
public class AwaitingReportStoreImpl implements AwaitingReportStore {
    private final ConcurrentMap<UUID, AwaitingReport> awaitingStore = new ConcurrentHashMap<>();
    private final Clock clock;

    @Override
    public void register(UUID requestId, String email) {
        AwaitingReport awaitingReport = new AwaitingReport(email, Instant.now(clock));

        awaitingStore.put(requestId, awaitingReport);
    }

    @Override
    public Optional<AwaitingReport> take(UUID requestId) {
        return Optional.ofNullable(awaitingStore.remove(requestId));
    }
}