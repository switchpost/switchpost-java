package run.switchpost.errors;

/** Base exception for all SwitchPost SDK errors. Unchecked. */
public class SwitchPostException extends RuntimeException {

  public SwitchPostException(String message) {
    super(message);
  }

  public SwitchPostException(String message, Throwable cause) {
    super(message, cause);
  }
}
