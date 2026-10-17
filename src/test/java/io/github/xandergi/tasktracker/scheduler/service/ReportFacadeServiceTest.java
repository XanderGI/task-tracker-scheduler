package io.github.xandergi.tasktracker.scheduler.service;

import io.github.xandergi.tasktracker.scheduler.client.BackendClient;
import io.github.xandergi.tasktracker.scheduler.publisher.TaskReportNotificationPublisher;
import io.github.xandergi.tasktracker.scheduler.service.impl.ReportFacadeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class ReportFacadeServiceTest {

    @Mock
    private BackendClient backendClient;

    @Mock
    private TaskReportNotificationPublisher publisher;

    private ReportFacadeServiceImpl service;

    @BeforeEach
    public void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-10-16T00:00:00Z"), ZoneOffset.UTC);
        service = new ReportFacadeServiceImpl(backendClient, Duration.ofHours(24), clock, publisher);
    }

    @Test
    void sendReport_requestsReportsSinceNowMinusWindow() {
        service.sendReport();

        verify(backendClient).getTaskReport(Instant.parse("2026-10-15T00:00:00Z"));
    }
}