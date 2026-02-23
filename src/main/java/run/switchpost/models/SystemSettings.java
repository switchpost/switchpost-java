package run.switchpost.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

/** Global system settings (admin only). */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record SystemSettings(
    long maxTasksPerTenant,
    long maxConcurrentRunsPerTenant,
    long defaultWorkerConcurrency,
    long runArchivalBatchSize,
    Long runArchivalAfterDays) {}
