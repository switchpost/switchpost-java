/*
 * Copyright 2026 SwitchPost Authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package run.switchpost;

import java.net.http.HttpClient;
import java.time.Duration;
import run.switchpost.internal.HttpRequestBuilder;
import run.switchpost.internal.ResponseHandler;
import run.switchpost.resources.*;

/**
 * Main entry point for the SwitchPost API.
 *
 * <p>Create a client using the builder:
 *
 * <pre>{@code
 * SwitchPostClient client = SwitchPostClient.builder()
 *     .baseUrl("https://switchpost.example.com")
 *     .apiKey("sp_...")
 *     .build();
 * }</pre>
 */
public final class SwitchPostClient {

  private final SwitchPostClientConfig config;
  private final TasksResource tasks;
  private final TriggersResource triggers;
  private final RunsResource runs;
  private final AttemptsResource attempts;
  private final WebhooksResource webhooks;
  private final PrincipalsResource principals;
  private final BindingsResource bindings;
  private final SettingsResource settings;
  private final AdminResource admin;

  private SwitchPostClient(SwitchPostClientConfig config) {
    this.config = config;

    HttpClient httpClient = HttpClient.newBuilder().connectTimeout(config.timeout()).build();
    var requestBuilder = new HttpRequestBuilder(config);
    var responseHandler = new ResponseHandler();

    this.tasks = new TasksResource(httpClient, requestBuilder, responseHandler);
    this.triggers = new TriggersResource(httpClient, requestBuilder, responseHandler);
    this.runs = new RunsResource(httpClient, requestBuilder, responseHandler);
    this.attempts = new AttemptsResource(httpClient, requestBuilder, responseHandler);
    this.webhooks = new WebhooksResource(httpClient, requestBuilder, responseHandler);
    this.principals = new PrincipalsResource(httpClient, requestBuilder, responseHandler);
    this.bindings = new BindingsResource(httpClient, requestBuilder, responseHandler);
    this.settings = new SettingsResource(httpClient, requestBuilder, responseHandler);
    this.admin = new AdminResource(httpClient, requestBuilder, responseHandler);
  }

  /** Access the Tasks API. */
  public TasksResource tasks() {
    return tasks;
  }

  /** Access the Triggers API. */
  public TriggersResource triggers() {
    return triggers;
  }

  /** Access the Runs API. */
  public RunsResource runs() {
    return runs;
  }

  /** Access the Attempts API. */
  public AttemptsResource attempts() {
    return attempts;
  }

  /** Access the Webhooks API. */
  public WebhooksResource webhooks() {
    return webhooks;
  }

  /** Access the Principals API. */
  public PrincipalsResource principals() {
    return principals;
  }

  /** Access the Bindings API. */
  public BindingsResource bindings() {
    return bindings;
  }

  /** Access the Settings API. */
  public SettingsResource settings() {
    return settings;
  }

  /** Access the Admin API. */
  public AdminResource admin() {
    return admin;
  }

  /** Get the client configuration. */
  public SwitchPostClientConfig config() {
    return config;
  }

  /** Create a new builder for {@link SwitchPostClient}. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builder for {@link SwitchPostClient}. */
  public static final class Builder {

    private String apiKey;
    private String accessToken;
    private String baseUrl;
    private Duration timeout = SwitchPostClientConfig.DEFAULT_TIMEOUT;
    private String version = SwitchPostClientConfig.DEFAULT_VERSION;

    private Builder() {}

    /** Set the API key for {@code Authorization: ApiKey} header authentication. */
    public Builder apiKey(String apiKey) {
      this.apiKey = apiKey;
      return this;
    }

    /** Set the access token for {@code Authorization: Bearer} authentication. */
    public Builder accessToken(String accessToken) {
      this.accessToken = accessToken;
      return this;
    }

    /** Set the base URL (required -- SwitchPost is self-hosted). */
    public Builder baseUrl(String baseUrl) {
      this.baseUrl = baseUrl;
      return this;
    }

    /** Set the request timeout (default: 30 seconds). */
    public Builder timeout(Duration timeout) {
      this.timeout = timeout;
      return this;
    }

    /** Set the API version (default: "0.0.0"). */
    public Builder version(String version) {
      this.version = version;
      return this;
    }

    /** Build the {@link SwitchPostClient}. */
    public SwitchPostClient build() {
      // Resolve base URL from env var if not set
      if (baseUrl == null || baseUrl.isBlank()) {
        baseUrl = System.getenv("SWITCHPOST_API_URL");
      }
      if (baseUrl == null || baseUrl.isBlank()) {
        throw new IllegalArgumentException(
            "Base URL is required. Use SwitchPostClient.builder().baseUrl(\"https://...\").build()"
                + " or set the SWITCHPOST_API_URL environment variable.");
      }
      // Resolve auth from env vars if not set
      if (apiKey == null || apiKey.isBlank()) {
        String envKey = System.getenv("SWITCHPOST_API_KEY");
        if (envKey != null && !envKey.isBlank()) {
          apiKey = envKey;
        }
      }
      if (accessToken == null || accessToken.isBlank()) {
        String envToken = System.getenv("SWITCHPOST_ACCESS_TOKEN");
        if (envToken != null && !envToken.isBlank()) {
          accessToken = envToken;
        }
      }
      if ((apiKey == null || apiKey.isBlank()) && (accessToken == null || accessToken.isBlank())) {
        throw new IllegalArgumentException(
            "Authentication is required. Provide apiKey() or accessToken(), "
                + "or set the SWITCHPOST_API_KEY or SWITCHPOST_ACCESS_TOKEN environment variable.");
      }
      if (baseUrl.endsWith("/")) {
        baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
      }
      var config = new SwitchPostClientConfig(apiKey, accessToken, baseUrl, timeout, version);
      return new SwitchPostClient(config);
    }
  }
}
