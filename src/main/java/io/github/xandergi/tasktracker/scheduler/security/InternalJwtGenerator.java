package io.github.xandergi.tasktracker.scheduler.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Component
public class InternalJwtGenerator {
    public static final String SCHEDULER_ISSUER = "scheduler";

    @Value("${internal.jwt.expiration}")
    private Duration expirationDuration;

    @Value("${internal.jwt.secret}")
    private String secretKeyString;

    private SecretKey key;

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(secretKeyString.getBytes(StandardCharsets.UTF_8));
    }

    public String createToken() {
        Instant now = Instant.now();
        Instant expire = now.plus(expirationDuration);

        return Jwts.builder()
                .subject(SCHEDULER_ISSUER)
                .issuer(SCHEDULER_ISSUER)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expire))
                .signWith(key)
                .compact();
    }
}