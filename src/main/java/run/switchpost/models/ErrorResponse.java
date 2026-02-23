package run.switchpost.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.util.List;

/**
 * RFC 7807 Problem Details error response.
 *
 * <p>Shape: {@code {"status": N, "title": "...", "detail": "...", "type": "...", "instance": "...",
 * "errors": [...]}}
 */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public record ErrorResponse(
    int status,
    String title,
    String detail,
    String type,
    String instance,
    List<ErrorDetail> errors) {

  /** A single validation error or sub-error. */
  @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
  @JsonIgnoreProperties(ignoreUnknown = true)
  public record ErrorDetail(String location, String message, Object value) {}
}
