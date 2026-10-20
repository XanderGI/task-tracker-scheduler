package io.github.xandergi.tasktracker.scheduler.service.impl;

import io.github.xandergi.tasktracker.scheduler.dto.UserTasksReportDto;
import io.github.xandergi.tasktracker.scheduler.event.SummarizeTaskRequestEvent;
import io.github.xandergi.tasktracker.scheduler.mapper.SummarizeTaskMapper;
import io.github.xandergi.tasktracker.scheduler.publisher.SummarizeTaskRequestPublisher;
import io.github.xandergi.tasktracker.scheduler.service.SummarizeRequestService;
import io.github.xandergi.tasktracker.scheduler.store.AwaitingReportStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SummarizeRequestServiceImpl implements SummarizeRequestService {
    private final SummarizeTaskRequestPublisher requestPublisher;
    private final AwaitingReportStore awaitingReportStore;
    private final SummarizeTaskMapper mapper;

    @Override
    public void submit(UserTasksReportDto report) {
        UUID requestId = UUID.randomUUID();

        awaitingReportStore.register(requestId, report.email());

        try {
            SummarizeTaskRequestEvent event = mapper.toRequestEvent(requestId, report);

            requestPublisher.send(event);
        } catch (Exception e) {
            log.error("failed to publish report: request id={}, email={}", requestId, report.email(), e);
        }
    }
}