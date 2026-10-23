package io.github.xandergi.tasktracker.scheduler.service.impl;

import io.github.xandergi.tasktracker.scheduler.event.SummarizeStatusCode;
import io.github.xandergi.tasktracker.scheduler.event.SummarizeTaskResponseEvent;
import io.github.xandergi.tasktracker.scheduler.service.ReportDeliveryService;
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
    private final ReportDeliveryService deliveryService;

    @Override
    public void handle(SummarizeTaskResponseEvent event) {
        awaitingReportStore.take(event.requestId())
                .ifPresentOrElse(
                        awaitingReport -> {
                            if (event.text() == null || event.status() != SummarizeStatusCode.OK) {
                                deliveryService.sendStubReport(awaitingReport.email());
                            } else {
                                deliveryService.sendReport(awaitingReport.email(), event.text());
                            }
                        },
                        () -> log.warn("report not found for request id={}", event.requestId())
                );
    }
}