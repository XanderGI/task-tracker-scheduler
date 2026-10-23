package io.github.xandergi.tasktracker.scheduler.service.impl;

import io.github.xandergi.tasktracker.scheduler.event.ReportTaskEvent;
import io.github.xandergi.tasktracker.scheduler.formatter.ReportEmailFormatter;
import io.github.xandergi.tasktracker.scheduler.publisher.TaskReportNotificationPublisher;
import io.github.xandergi.tasktracker.scheduler.service.ReportDeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReportDeliveryServiceImpl implements ReportDeliveryService {
    private final TaskReportNotificationPublisher publisher;
    private final ReportEmailFormatter formatter;

    @Override
    public void sendReport(String email, String text) {
        String title = formatter.formatTitle();
        ReportTaskEvent reportEvent = new ReportTaskEvent(email, title, text);
        publisher.sendReport(reportEvent);
    }

    @Override
    public void sendStubReport(String email) {
        String stubText = formatter.getStubText();
        sendReport(email, stubText);
    }
}