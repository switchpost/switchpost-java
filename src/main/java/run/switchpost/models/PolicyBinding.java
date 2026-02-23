package run.switchpost.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

/** RBAC policy binding linking a principal to a role on a resource. */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record PolicyBinding(
    String id,
    String tenantId,
    String principalId,
    String role,
    String resourceType,
    String resourceId,
    CreatedInfo created) {}
