package run.switchpost.errors;

import java.util.List;
import run.switchpost.models.ErrorResponse;

/** HTTP 404 Not Found. */
public class NotFoundException extends ApiException {

  public NotFoundException(
      String message,
      int statusCode,
      String title,
      String type,
      String instance,
      List<ErrorResponse.ErrorDetail> errors) {
    super(message, statusCode, title, type, instance, errors);
  }
}
