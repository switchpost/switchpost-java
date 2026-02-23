package run.switchpost;

import java.time.Duration;

/**
 * Immutable configuration for the SwitchPost API client.
 *
 * <p>SwitchPost is self-hosted, so there is no default base URL. Authentication is via API key
 * ({@code Authorization: ApiKey}) or bearer token ({@code Authorization: Bearer}).
 */
public record SwitchPostClientConfig(
    String apiKey, String accessToken, String baseUrl, Duration timeout, String version) {

  /** Default request timeout. */
  public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);

  /** Default API version. */
  public static final String DEFAULT_VERSION = "0.0.0";
}
