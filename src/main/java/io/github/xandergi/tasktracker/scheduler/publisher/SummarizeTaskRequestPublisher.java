package io.github.xandergi.tasktracker.scheduler.publisher;

import io.github.xandergi.tasktracker.scheduler.event.SummarizeTaskRequestEvent;

public interface SummarizeTaskRequestPublisher {

    void send(SummarizeTaskRequestEvent event);
}