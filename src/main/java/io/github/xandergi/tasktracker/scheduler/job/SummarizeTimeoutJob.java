package io.github.xandergi.tasktracker.scheduler.job;

import io.github.xandergi.tasktracker.scheduler.service.SummarizeTimeoutService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SummarizeTimeoutJob {
    private final SummarizeTimeoutService timeoutService;

    @Scheduled(fixedDelayString = "${summarization.timeout-check}")
    void run() {
        timeoutService.processTimeout();
    }
}