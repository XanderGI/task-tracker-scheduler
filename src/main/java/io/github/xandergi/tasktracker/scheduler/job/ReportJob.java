package io.github.xandergi.tasktracker.scheduler.job;

import io.github.xandergi.tasktracker.scheduler.service.ReportFacadeService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReportJob {
    private final ReportFacadeService facadeService;

    @Scheduled(cron = "${report.cron}", zone = "${app.timezone}")
    void run() {
        facadeService.sendReport();
    }
}