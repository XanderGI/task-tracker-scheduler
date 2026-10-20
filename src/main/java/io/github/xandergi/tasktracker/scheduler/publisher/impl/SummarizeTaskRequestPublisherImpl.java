package io.github.xandergi.tasktracker.scheduler.publisher.impl;

import io.github.xandergi.tasktracker.scheduler.event.SummarizeTaskRequestEvent;
import io.github.xandergi.tasktracker.scheduler.publisher.SummarizeTaskRequestPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SummarizeTaskRequestPublisherImpl implements SummarizeTaskRequestPublisher {
    private final KafkaTemplate<String, SummarizeTaskRequestEvent> kafkaTemplate;

    @Value("${app.kafka.topics.summarization-requests}")
    private String summarizeRequestTopic;

    @Override
    public void send(SummarizeTaskRequestEvent event) {
        String key = event.requestId().toString();

        kafkaTemplate.send(summarizeRequestTopic, key, event)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        log.error("Failed to send message! request id={} cause by:", key, exception);
                    } else {
                        log.info("Sent message: request id={}, partition={}, offset={}",
                                result.getProducerRecord().key(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}