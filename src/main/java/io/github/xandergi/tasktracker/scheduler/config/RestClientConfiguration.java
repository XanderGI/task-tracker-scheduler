package io.github.xandergi.tasktracker.scheduler.config;

import io.github.xandergi.tasktracker.scheduler.security.SecurityTokenInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@Slf4j
public class RestClientConfiguration {

    @Bean
    public RestClient restClient(
            RestClient.Builder restClientBuilder,
            SecurityTokenInterceptor interceptor,
            @Value("${backend.base-url}") String backendBaseUrl
    ) {
        return restClientBuilder
                .baseUrl(backendBaseUrl)
                .requestInterceptor(interceptor)
                .build();
    }
}