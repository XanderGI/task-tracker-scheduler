package io.github.xandergi.tasktracker.scheduler.job;

import io.github.xandergi.tasktracker.scheduler.service.ReportFacadeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReportJob {
    private final ReportFacadeService facadeService;

    @Scheduled(cron = "${report.cron}", zone = "${app.timezone}")
    void run() {
        facadeService.sendReport();
    }
}