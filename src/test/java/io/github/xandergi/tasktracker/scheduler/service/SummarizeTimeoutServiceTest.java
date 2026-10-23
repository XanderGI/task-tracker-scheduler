package io.github.xandergi.tasktracker.scheduler.service;

import io.github.xandergi.tasktracker.scheduler.service.impl.SummarizeTimeoutServiceImpl;
import io.github.xandergi.tasktracker.scheduler.store.AwaitingReport;
import io.github.xandergi.tasktracker.scheduler.store.AwaitingReportStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SummarizeTimeoutServiceTest {

    @Mock
    private AwaitingReportStore store;

    @Mock
    private ReportDeliveryService deliveryService;

    private SummarizeTimeoutService timeoutService;

    private final Duration testTimeout = Duration.ofMinutes(5);

    private UUID firstId;
    private UUID secondId;
    private final String firstEmail = "user1@gmail.com";
    private final String secondEmail = "user2@gmail.com";

    private AwaitingReport firstReport;
    private AwaitingReport secondReport;

    @BeforeEach
    void setUp() {
        timeoutService = new SummarizeTimeoutServiceImpl(store, deliveryService, testTimeout);
        firstId = UUID.randomUUID();
        secondId = UUID.randomUUID();

        firstReport = new AwaitingReport(firstEmail, Instant.now());
        secondReport = new AwaitingReport(secondEmail, Instant.now());
    }

    @Test
    void shouldSendStubReportsForEveryExpiredReport() {
        when(store.takeExpired(testTimeout)).thenReturn(Map.of(
                firstId, firstReport,
                secondId, secondReport
        ));

        timeoutService.processTimeout();

        verify(deliveryService).sendStubReport(firstEmail);
        verify(deliveryService).sendStubReport(secondEmail);
        verifyNoMoreInteractions(deliveryService);
    }

    @Test
    void shouldContinueProcessing_WhenOneDeliveryFails() {
        Map<UUID, AwaitingReport> expiredMap = new LinkedHashMap<>();
        expiredMap.put(firstId, firstReport);
        expiredMap.put(secondId, secondReport);

        when(store.takeExpired(testTimeout)).thenReturn(expiredMap);

        doThrow(new RuntimeException("Send exception"))
                .when(deliveryService).sendStubReport(firstEmail);

        timeoutService.processTimeout();

        verify(deliveryService).sendStubReport(firstEmail);
        verify(deliveryService).sendStubReport(secondEmail);
    }
}