package io.github.xandergi.tasktracker.scheduler.service;

public interface ReportDeliveryService {

    void sendReport(String email, String text);

    void sendStubReport(String email);
}