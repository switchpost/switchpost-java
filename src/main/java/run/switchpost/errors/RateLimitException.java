package run.switchpost.errors;

import java.util.List;
import run.switchpost.models.ErrorResponse;

/** HTTP 429 Too Many Requests. */
public class RateLimitException extends ApiException {

  public RateLimitException(
      String message,
      int statusCode,
      String title,
      String type,
      String instance,
      List<ErrorResponse.ErrorDetail> errors) {
    super(message, statusCode, title, type, instance, errors);
  }
}
