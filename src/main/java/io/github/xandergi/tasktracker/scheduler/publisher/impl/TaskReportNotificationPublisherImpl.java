package io.github.xandergi.tasktracker.scheduler.publisher.impl;

import io.github.xandergi.tasktracker.scheduler.dto.UserTasksReportDto;
import io.github.xandergi.tasktracker.scheduler.event.ReportTaskEvent;
import io.github.xandergi.tasktracker.scheduler.formatter.ReportEmailFormatter;
import io.github.xandergi.tasktracker.scheduler.publisher.TaskReportNotificationPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TaskReportNotificationPublisherImpl implements TaskReportNotificationPublisher {
    private final KafkaTemplate<String, ReportTaskEvent> kafkaTemplate;
    private final ReportEmailFormatter formatter;

    @Value("${app.kafka.topics.email-sending-tasks}")
    private String emailSenderTopic;

    @Override
    public void sendTaskReport(UserTasksReportDto report) {
        String text = formatter.format(report);
        String title = formatter.formatTitle();

        ReportTaskEvent event = new ReportTaskEvent(report.email(), title, text);

        kafkaTemplate.send(emailSenderTopic, report.email(), event)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        log.error("Failed to send message! email={} cause by:", report.email(), exception);
                    } else {
                        log.info("Sent message: email={}, partition={}, offset={}",
                                result.getProducerRecord().key(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}