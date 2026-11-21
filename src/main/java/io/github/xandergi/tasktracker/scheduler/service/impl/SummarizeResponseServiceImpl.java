package io.github.xandergi.tasktracker.scheduler.service.impl;

import io.github.xandergi.tasktracker.scheduler.client.BackendClient;
import io.github.xandergi.tasktracker.scheduler.dto.LatestReportWriteDto;
import io.github.xandergi.tasktracker.scheduler.event.SummarizeStatusCode;
import io.github.xandergi.tasktracker.scheduler.event.SummarizeTaskResponseEvent;
import io.github.xandergi.tasktracker.scheduler.exception.BackendApiException;
import io.github.xandergi.tasktracker.scheduler.service.ReportDeliveryService;
import io.github.xandergi.tasktracker.scheduler.service.SummarizeResponseService;
import io.github.xandergi.tasktracker.scheduler.store.AwaitingReportStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.time.Clock;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class SummarizeResponseServiceImpl implements SummarizeResponseService {
    private final AwaitingReportStore awaitingReportStore;
    private final ReportDeliveryService deliveryService;
    private final BackendClient backendClient;
    private final Clock clock;

    @Override
    public void handle(SummarizeTaskResponseEvent event) {
        awaitingReportStore.take(event.requestId())
                .ifPresentOrElse(
                        awaitingReport -> {
                            if (event.text() == null || event.status() != SummarizeStatusCode.OK) {
                                deliveryService.sendStubReport(awaitingReport.email());
                                log.info("send stub report: requestId={}, email={}", event.requestId(), awaitingReport.email());
                            } else {

                                LatestReportWriteDto report = new LatestReportWriteDto(
                                        awaitingReport.email(),
                                        event.requestId(),
                                        awaitingReport.createdAt(),
                                        Instant.now(clock),
                                        event.text()
                                );

                                try {
                                    backendClient.saveLatestReport(report);
                                } catch (BackendApiException | RestClientException e) {
                                    log.error("Failed to save latest report: requestId={}", event.requestId(), e);
                                }

                                deliveryService.sendReport(awaitingReport.email(), event.text());
                                log.info("send summarization report: requestId={}, email={}", event.requestId(), awaitingReport.email());
                            }
                        },
                        () -> log.warn("report not found for request id={}", event.requestId())
                );
    }
}