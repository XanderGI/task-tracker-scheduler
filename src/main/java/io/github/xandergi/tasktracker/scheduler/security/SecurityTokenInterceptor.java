package io.github.xandergi.tasktracker.scheduler.security;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class SecurityTokenInterceptor implements ClientHttpRequestInterceptor {
    private final InternalJwtGenerator jwtGenerator;

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        String token = jwtGenerator.createToken();

        request.getHeaders().setBearerAuth(token);

        return execution.execute(request, body);
    }
}