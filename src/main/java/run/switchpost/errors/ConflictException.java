package run.switchpost.errors;

import java.util.List;
import run.switchpost.models.ErrorResponse;

/** HTTP 409 Conflict. */
public class ConflictException extends ApiException {

  public ConflictException(
      String message,
      int statusCode,
      String title,
      String type,
      String instance,
      List<ErrorResponse.ErrorDetail> errors) {
    super(message, statusCode, title, type, instance, errors);
  }
}
