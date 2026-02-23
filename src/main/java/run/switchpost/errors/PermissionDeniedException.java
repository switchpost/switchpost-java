package run.switchpost.errors;

import java.util.List;
import run.switchpost.models.ErrorResponse;

/** HTTP 403 Forbidden. */
public class PermissionDeniedException extends ApiException {

  public PermissionDeniedException(
      String message,
      int statusCode,
      String title,
      String type,
      String instance,
      List<ErrorResponse.ErrorDetail> errors) {
    super(message, statusCode, title, type, instance, errors);
  }
}
