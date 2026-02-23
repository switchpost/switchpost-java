package run.switchpost.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.time.Instant;

/** Full trigger representation. */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record Trigger(
    String id,
    String taskId,
    String type,
    String name,
    boolean enabled,
    String schedule,
    String timezone,
    String sourceTaskId,
    String onStatus,
    Boolean forwardResult,
    Object defaultPayload,
    String payloadMapping,
    String queueAdapterType,
    Object queueAdapterConfig,
    Instant lastFiredAt,
    Instant nextFireAt,
    AuditInfo audit) {}
