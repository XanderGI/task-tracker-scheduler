package io.github.xandergi.tasktracker.scheduler.service.impl;

import io.github.xandergi.tasktracker.scheduler.client.BackendClient;
import io.github.xandergi.tasktracker.scheduler.dto.UserTasksReportDto;
import io.github.xandergi.tasktracker.scheduler.publisher.TaskReportNotificationPublisher;
import io.github.xandergi.tasktracker.scheduler.service.ReportFacadeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
public class ReportFacadeServiceImpl implements ReportFacadeService {
    private final BackendClient backendClient;
    private final Duration window;
    private final Clock clock;
    private final TaskReportNotificationPublisher publisher;

    public ReportFacadeServiceImpl(BackendClient backendClient,
                                   @Value("${report.window}") Duration window,
                                   Clock clock,
                                   TaskReportNotificationPublisher publisher
    ) {
        this.backendClient = backendClient;
        this.window = window;
        this.clock = clock;
        this.publisher = publisher;
    }

    @Override
    public void sendReport() {
        Instant since = Instant.now(clock).minus(window);

        List<UserTasksReportDto> reports = backendClient.getTaskReport(since);

        log.info("count of clients: {}", reports.size());

        for (UserTasksReportDto report : reports) {
            try {
                publisher.sendTaskReport(report);
            } catch (Exception e) {
                log.error("failed to publish report for {}", report.email(), e);
            }
        }

    }
}