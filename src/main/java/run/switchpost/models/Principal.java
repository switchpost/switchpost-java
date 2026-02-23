package run.switchpost.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.time.Instant;

/** Full principal (API key or user) representation. */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record Principal(
    String id,
    String type,
    String name,
    String email,
    String oauthProvider,
    String oauthSubject,
    String keyPrefix,
    Instant expiresAt,
    Instant lastSeenAt,
    AuditInfo audit) {}
