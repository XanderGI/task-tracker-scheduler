package io.github.xandergi.tasktracker.scheduler.exception;

public class BackendApiException extends RuntimeException {
    public BackendApiException(String message) {
        super(message);
    }
}