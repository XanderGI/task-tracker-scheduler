package io.github.xandergi.tasktracker.scheduler.store;

import io.github.xandergi.tasktracker.scheduler.store.impl.AwaitingReportStoreImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
public class AwaitingReportStoreTest {

    private AwaitingReportStore store;

    private final UUID requestId = UUID.randomUUID();
    private final String email = "test@gmail.com";

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-10-21T12:00:00Z"), ZoneOffset.UTC);
        store = new AwaitingReportStoreImpl(fixedClock);
        store.register(requestId, email);
    }

    @Test
    void shouldNotTakeReport_WhenTimeoutNotReached() {
        assertThat(store.takeExpired(Duration.ofMinutes(5))).isEmpty();
        assertThat(store.take(requestId)).isPresent();
    }

    @Test
    void shouldTakeReport_WhenReportIsExpired() {
        Map<UUID, AwaitingReport> expiredReports = store.takeExpired(Duration.ofMinutes(-5));

        assertThat(expiredReports).containsKey(requestId);
        assertThat(expiredReports.get(requestId).email()).isEqualTo(email);

        assertThat(store.take(requestId)).isEmpty();
    }

    @Test
    void shouldNotTakeReport_WhenReportIsExactlyOnBoundary() {
        assertThat(store.takeExpired(Duration.ofMinutes(0))).isEmpty();
        assertThat(store.take(requestId)).isPresent();
    }
}