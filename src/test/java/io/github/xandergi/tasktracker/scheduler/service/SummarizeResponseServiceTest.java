package io.github.xandergi.tasktracker.scheduler.service;

import io.github.xandergi.tasktracker.scheduler.event.ReportTaskEvent;
import io.github.xandergi.tasktracker.scheduler.event.SummarizeStatusCode;
import io.github.xandergi.tasktracker.scheduler.event.SummarizeTaskResponseEvent;
import io.github.xandergi.tasktracker.scheduler.formatter.ReportEmailFormatter;
import io.github.xandergi.tasktracker.scheduler.publisher.TaskReportNotificationPublisher;
import io.github.xandergi.tasktracker.scheduler.service.impl.SummarizeResponseServiceImpl;
import io.github.xandergi.tasktracker.scheduler.store.AwaitingReportStore;
import io.github.xandergi.tasktracker.scheduler.store.impl.AwaitingReportStoreImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SummarizeResponseServiceTest {

    @Mock
    private TaskReportNotificationPublisher publisher;

    @Mock
    private ReportEmailFormatter formatter;

    private AwaitingReportStore store;

    private SummarizeResponseService service;

    @Captor
    private ArgumentCaptor<ReportTaskEvent> captor;

    private final UUID requestId = UUID.randomUUID();
    private final String expectedEmail = "test@gmail.com";
    private final String expectedTitle = "test title";
    private final String expectedText = "test text";

    @BeforeEach
    void setUp() {
        store = new AwaitingReportStoreImpl(Clock.fixed(Instant.parse("2026-10-21T10:00:00Z"), ZoneOffset.UTC));
        store.register(requestId, expectedEmail);

        service = new SummarizeResponseServiceImpl(store, publisher, formatter);
    }

    @Test
    void shouldSendCorrectReport_WhenStatusOk() {
        SummarizeTaskResponseEvent event = new SummarizeTaskResponseEvent(requestId, SummarizeStatusCode.OK, expectedText);

        when(formatter.formatTitle()).thenReturn(expectedTitle);

        service.handle(event);

        verify(publisher).sendReport(captor.capture());

        ReportTaskEvent reportTaskEvent = captor.getValue();

        assertThat(reportTaskEvent.recipient()).isEqualTo(expectedEmail);
        assertThat(reportTaskEvent.title()).isEqualTo(expectedTitle);
        assertThat(reportTaskEvent.text()).isEqualTo(expectedText);
    }

    @Test
    void shouldSendStubReport_WhenStatusError() {
        String stubText = "test stub-text";
        SummarizeTaskResponseEvent event = new SummarizeTaskResponseEvent(requestId, SummarizeStatusCode.ERROR, null);

        when(formatter.formatTitle()).thenReturn(expectedTitle);
        when(formatter.getStubText()).thenReturn(stubText);

        service.handle(event);

        verify(publisher).sendReport(captor.capture());
        ReportTaskEvent reportTaskEvent = captor.getValue();

        assertThat(reportTaskEvent.text()).isEqualTo(stubText);
    }

    @Test
    void shouldNotSendReport_WhenReportNotFoundInStore() {
        UUID unknownRequestId = UUID.randomUUID();
        SummarizeTaskResponseEvent event = new SummarizeTaskResponseEvent(unknownRequestId, SummarizeStatusCode.OK, expectedText);

        service.handle(event);

        verifyNoInteractions(publisher);
    }

    @Test
    void shouldSendStubReport_WhenStatusIsOkButTextIsNull() {
        String stubText = "test stub-text";
        SummarizeTaskResponseEvent event = new SummarizeTaskResponseEvent(requestId, SummarizeStatusCode.OK, null);

        when(formatter.formatTitle()).thenReturn(expectedTitle);
        when(formatter.getStubText()).thenReturn(stubText);

        service.handle(event);
        service.handle(event);

        verify(publisher, times(1)).sendReport(captor.capture());

        ReportTaskEvent reportTaskEvent = captor.getValue();

        assertThat(reportTaskEvent.text()).isEqualTo(stubText);
    }
}