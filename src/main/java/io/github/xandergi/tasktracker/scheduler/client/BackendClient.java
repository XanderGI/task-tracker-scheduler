package io.github.xandergi.tasktracker.scheduler.client;

import io.github.xandergi.tasktracker.scheduler.dto.LatestReportWriteDto;
import io.github.xandergi.tasktracker.scheduler.dto.UserTasksReportDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class BackendClient {
    private final RestClient client;

    @Value("${backend.api.url.get-report}")
    private String getReportUrl;

    public List<UserTasksReportDto> getTaskReport(Instant since) {
        List<UserTasksReportDto> result = client.get()
                .uri(getReportUrl, since)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        return Objects.requireNonNullElse(result, List.of());
    }

    public void saveLatestReport(LatestReportWriteDto report) {
        client.put()
                .uri("/internal/reports/latest")
                .contentType(MediaType.APPLICATION_JSON)
                .body(report)
                .retrieve()
                .toBodilessEntity();
    }
}
