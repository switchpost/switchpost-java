package run.switchpost.errors;

import java.util.List;
import run.switchpost.models.ErrorResponse;

/** HTTP 422 Unprocessable Entity. */
public class UnprocessableEntityException extends ApiException {

  public UnprocessableEntityException(
      String message,
      int statusCode,
      String title,
      String type,
      String instance,
      List<ErrorResponse.ErrorDetail> errors) {
    super(message, statusCode, title, type, instance, errors);
  }
}
