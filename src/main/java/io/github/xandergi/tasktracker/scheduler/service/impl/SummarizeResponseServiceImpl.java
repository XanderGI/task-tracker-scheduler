package io.github.xandergi.tasktracker.scheduler.service.impl;

import io.github.xandergi.tasktracker.scheduler.event.ReportTaskEvent;
import io.github.xandergi.tasktracker.scheduler.event.SummarizeStatusCode;
import io.github.xandergi.tasktracker.scheduler.event.SummarizeTaskResponseEvent;
import io.github.xandergi.tasktracker.scheduler.formatter.ReportEmailFormatter;
import io.github.xandergi.tasktracker.scheduler.publisher.TaskReportNotificationPublisher;
import io.github.xandergi.tasktracker.scheduler.service.SummarizeResponseService;
import io.github.xandergi.tasktracker.scheduler.store.AwaitingReportStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SummarizeResponseServiceImpl implements SummarizeResponseService {
    private final AwaitingReportStore awaitingReportStore;
    private final TaskReportNotificationPublisher publisher;
    private final ReportEmailFormatter formatter;

    @Override
    public void handle(SummarizeTaskResponseEvent event) {
        awaitingReportStore.take(event.requestId())
                .ifPresentOrElse(
                        awaitingReport -> sendReportEmail(awaitingReport.email(), resolveText(event)),
                        () -> log.warn("report not found for request id={}", event.requestId())
                );
    }

    private String resolveText(SummarizeTaskResponseEvent event) {
        return event.text() == null || event.status() != SummarizeStatusCode.OK ?
                formatter.getStubText() : event.text();
    }

    private void sendReportEmail(String email, String text) {
        String title = formatter.formatTitle();
        ReportTaskEvent reportEvent = new ReportTaskEvent(email, title, text);
        publisher.sendReport(reportEvent);
    }
}