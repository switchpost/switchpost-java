package run.switchpost.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.util.List;

/** Full task representation. */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record Task(
    String id,
    String name,
    String endpointUrl,
    long timeoutMs,
    RetryPolicy retryPolicy,
    List<Long> successCodes,
    List<Long> permanentFailureCodes,
    boolean storeResponse,
    Long resultTtlSeconds,
    Long maxConcurrency,
    RateLimit rateLimit,
    AuditInfo audit) {}
