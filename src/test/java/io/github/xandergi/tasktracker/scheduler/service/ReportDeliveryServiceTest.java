package io.github.xandergi.tasktracker.scheduler.service;

import io.github.xandergi.tasktracker.scheduler.event.ReportTaskEvent;
import io.github.xandergi.tasktracker.scheduler.formatter.ReportEmailFormatter;
import io.github.xandergi.tasktracker.scheduler.publisher.TaskReportNotificationPublisher;
import io.github.xandergi.tasktracker.scheduler.service.impl.ReportDeliveryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ReportDeliveryServiceTest {

    @Mock
    private TaskReportNotificationPublisher publisher;

    @Mock
    private ReportEmailFormatter formatter;

    @InjectMocks
    private ReportDeliveryServiceImpl deliveryService;

    @Captor
    private ArgumentCaptor<ReportTaskEvent> argumentCaptor;

    private final String expectedEmail = "test@gmail.com";
    private final String expectedText = "test text";
    private final String expectedTitle = "text title";
    private final String expectedStubText = "test stub text";

    @Test
    void shouldPackAndSendCorrectReport() {
        when(formatter.formatTitle()).thenReturn(expectedTitle);

        deliveryService.sendReport(expectedEmail, expectedText);

        verify(publisher).sendReport(argumentCaptor.capture());
        ReportTaskEvent event = argumentCaptor.getValue();

        assertThat(event.recipient()).isEqualTo(expectedEmail);
        assertThat(event.title()).isEqualTo(expectedTitle);
        assertThat(event.text()).isEqualTo(expectedText);
    }

    @Test
    void shouldPackAndSendStubReport() {
        when(formatter.formatTitle()).thenReturn(expectedTitle);
        when(formatter.getStubText()).thenReturn(expectedStubText);

        deliveryService.sendStubReport(expectedEmail);

        verify(publisher).sendReport(argumentCaptor.capture());
        ReportTaskEvent event = argumentCaptor.getValue();

        assertThat(event.recipient()).isEqualTo(expectedEmail);
        assertThat(event.title()).isEqualTo(expectedTitle);
        assertThat(event.text()).isEqualTo(expectedStubText);
    }
}