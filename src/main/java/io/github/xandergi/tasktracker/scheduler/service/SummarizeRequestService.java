package io.github.xandergi.tasktracker.scheduler.service;

import io.github.xandergi.tasktracker.scheduler.dto.UserTasksReportDto;

public interface SummarizeRequestService {

    void submit(UserTasksReportDto report);
}