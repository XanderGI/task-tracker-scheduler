package io.github.xandergi.tasktracker.scheduler.config;

import io.github.xandergi.tasktracker.scheduler.exception.BackendApiException;
import io.github.xandergi.tasktracker.scheduler.security.SecurityTokenInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;

@Configuration
public class RestClientConfiguration {

    @Bean
    public RestClient restClient(
            RestClient.Builder restClientBuilder,
            SecurityTokenInterceptor interceptor,
            @Value("${backend.base-url}") String backendBaseUrl
    ) {
        return restClientBuilder
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
                    HttpStatusCode code = response.getStatusCode();
                    String errorBody = new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8);

                    throw new BackendApiException("Backend API error. Status: %s, Body: %s".formatted(code, errorBody));
                })
                .baseUrl(backendBaseUrl)
                .requestInterceptor(interceptor)
                .build();
    }
}