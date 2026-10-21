package io.github.xandergi.tasktracker.scheduler.service;

import io.github.xandergi.tasktracker.scheduler.event.SummarizeTaskResponseEvent;

public interface SummarizeResponseService {

    void handle(SummarizeTaskResponseEvent event);
}