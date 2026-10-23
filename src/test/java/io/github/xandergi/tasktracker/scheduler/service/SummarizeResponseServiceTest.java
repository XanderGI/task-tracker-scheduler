package io.github.xandergi.tasktracker.scheduler.service;

import io.github.xandergi.tasktracker.scheduler.event.SummarizeStatusCode;
import io.github.xandergi.tasktracker.scheduler.event.SummarizeTaskResponseEvent;
import io.github.xandergi.tasktracker.scheduler.service.impl.SummarizeResponseServiceImpl;
import io.github.xandergi.tasktracker.scheduler.store.AwaitingReportStore;
import io.github.xandergi.tasktracker.scheduler.store.impl.AwaitingReportStoreImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SummarizeResponseServiceTest {

    @Mock
    private ReportDeliveryService deliveryService;

    private AwaitingReportStore store;

    private SummarizeResponseService service;

    private final UUID requestId = UUID.randomUUID();
    private final String expectedEmail = "test@gmail.com";
    private final String expectedText = "test text";

    @BeforeEach
    void setUp() {
        store = new AwaitingReportStoreImpl(Clock.fixed(Instant.parse("2026-10-21T10:00:00Z"), ZoneOffset.UTC));
        store.register(requestId, expectedEmail);

        service = new SummarizeResponseServiceImpl(store, deliveryService);
    }

    @Test
    void shouldSendCorrectReport_WhenStatusOk() {
        SummarizeTaskResponseEvent event = new SummarizeTaskResponseEvent(requestId, SummarizeStatusCode.OK, expectedText);

        service.handle(event);

        verify(deliveryService).sendReport(expectedEmail, expectedText);
        verifyNoMoreInteractions(deliveryService);
    }

    @Test
    void shouldSendStubReport_WhenStatusError() {
        SummarizeTaskResponseEvent event = new SummarizeTaskResponseEvent(requestId, SummarizeStatusCode.ERROR, expectedText);

        service.handle(event);

        verify(deliveryService).sendStubReport(expectedEmail);
        verifyNoMoreInteractions(deliveryService);
    }

    @Test
    void shouldNotSendReport_WhenReportNotFoundInStore() {
        UUID unknownRequestId = UUID.randomUUID();
        SummarizeTaskResponseEvent event = new SummarizeTaskResponseEvent(unknownRequestId, SummarizeStatusCode.OK, expectedText);

        service.handle(event);

        verifyNoInteractions(deliveryService);
    }

    @Test
    void shouldSendStubReport_WhenStatusIsOkButTextIsNull() {
        SummarizeTaskResponseEvent event = new SummarizeTaskResponseEvent(requestId, SummarizeStatusCode.OK, null);

        service.handle(event);
        service.handle(event);

        verify(deliveryService, times(1)).sendStubReport(expectedEmail);
    }
}