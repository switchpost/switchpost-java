package run.switchpost.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.util.List;

/** Tenant-scoped configuration. */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record TenantSettings(
    long defaultMaxAttempts,
    long defaultInitialDelayMs,
    List<String> webhookAllowedDomains,
    boolean oauthAutoProvisioning,
    long apiRateLimitPerMinute,
    long apiRateLimitBurstSize,
    long maxBatchSize,
    long defaultPriority,
    Long defaultResultTtlSeconds) {}
