package run.switchpost.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.time.Instant;

/** Full task run representation. */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record TaskRun(
    String id,
    String taskId,
    String triggerId,
    String status,
    long maxAttempts,
    String endpointUrl,
    long priority,
    Long maxConcurrency,
    Long rateLimitMaxPerSecond,
    Object payload,
    Instant startedAt,
    Instant completedAt,
    Instant cancelledAt,
    String cancelledBy,
    CreatedInfo created) {}
