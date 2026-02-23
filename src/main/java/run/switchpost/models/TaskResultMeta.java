package run.switchpost.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.time.Instant;

/** Metadata about a stored task result. */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record TaskResultMeta(
    String id,
    String attemptId,
    String runId,
    long statusCode,
    String blobUrl,
    Instant storedAt,
    String contentType,
    Long contentLength,
    Object responseHeaders,
    Instant expiresAt) {}
