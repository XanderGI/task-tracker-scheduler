package io.github.xandergi.tasktracker.scheduler.service.impl;

import io.github.xandergi.tasktracker.scheduler.service.ReportDeliveryService;
import io.github.xandergi.tasktracker.scheduler.service.SummarizeTimeoutService;
import io.github.xandergi.tasktracker.scheduler.store.AwaitingReport;
import io.github.xandergi.tasktracker.scheduler.store.AwaitingReportStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class SummarizeTimeoutServiceImpl implements SummarizeTimeoutService {
    private final AwaitingReportStore store;
    private final ReportDeliveryService deliveryService;
    private final Duration timeout;

    public SummarizeTimeoutServiceImpl(
            AwaitingReportStore store,
            ReportDeliveryService deliveryService,
            @Value("${summarization.timeout}") Duration timeout
    ) {
        this.store = store;
        this.deliveryService = deliveryService;
        this.timeout = timeout;
    }

    @Override
    public void processTimeout() {
        Map<UUID, AwaitingReport> expiredReports = store.takeExpired(timeout);

        for (Map.Entry<UUID, AwaitingReport> entry : expiredReports.entrySet()) {
            String email = entry.getValue().email();

            try {
                deliveryService.sendStubReport(email);

                log.warn("New expired request: request id={}, email={}",
                        entry.getKey(),
                        email);
            } catch (Exception e) {
                log.error("failed to publish stub-entry: request id={}, email={}",
                        entry.getKey(),
                        email,
                        e);
            }
        }
    }
}