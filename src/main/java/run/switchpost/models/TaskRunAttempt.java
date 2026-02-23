package run.switchpost.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.time.Instant;

/** Full task run attempt representation. */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record TaskRunAttempt(
    String id,
    String runId,
    long attemptNumber,
    String status,
    Instant scheduledAt,
    Instant createdAt,
    String createdBy,
    Instant startedAt,
    Instant completedAt,
    Long responseStatusCode,
    String errorMessage,
    Object requestHeaders,
    Object responseHeaders) {}
