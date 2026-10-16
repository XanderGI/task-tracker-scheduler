package io.github.xandergi.tasktracker.scheduler.job;

import io.github.xandergi.tasktracker.scheduler.client.BackendClient;
import io.github.xandergi.tasktracker.scheduler.dto.UserTasksReportDto;
import io.github.xandergi.tasktracker.scheduler.publisher.TaskReportNotificationPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Slf4j
@Component
public class ReportJob {
    private final BackendClient backendClient;
    private final Duration window;
    private final Clock clock;
    private final TaskReportNotificationPublisher publisher;


    public ReportJob(
            BackendClient backendClient,
            @Value("${report.window}") Duration window,
            Clock clock,
            TaskReportNotificationPublisher publisher
    ) {
        this.backendClient = backendClient;
        this.window = window;
        this.clock = clock;
        this.publisher = publisher;
    }

    @Scheduled(cron = "${report.cron}", zone = "${app.timezone}")
    public void getReport() {
        Instant since = Instant.now(clock).minus(window);

        try {
            List<UserTasksReportDto> reports = backendClient.getTaskReport(since);

            for (UserTasksReportDto report : reports) {
                try {
                    publisher.sendTaskReport(report);
                } catch (Exception e) {
                    log.error("failed to publish report for {}", report.email(), e);
                }
            }

            log.info("count of clients: {}", reports.size());
        } catch (RestClientException e) {
            log.error("backend-service was failed! since={}", since, e);
        }

    }
}