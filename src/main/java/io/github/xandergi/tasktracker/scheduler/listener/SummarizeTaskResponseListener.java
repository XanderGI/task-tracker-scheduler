package io.github.xandergi.tasktracker.scheduler.listener;

import io.github.xandergi.tasktracker.scheduler.event.SummarizeTaskResponseEvent;
import io.github.xandergi.tasktracker.scheduler.service.SummarizeResponseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SummarizeTaskResponseListener {
    private final SummarizeResponseService responseService;

    @KafkaListener(topics = "${app.kafka.topics.summarization-responses}")
    public void handle(SummarizeTaskResponseEvent event) {
        log.info("handle message: request id={}, status={}, text={}",
                event.requestId(),
                event.status(),
                event.text());

        responseService.handle(event);
    }
}