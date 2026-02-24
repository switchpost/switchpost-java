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

package run.switchpost.internal;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import run.switchpost.SwitchPostClientConfig;

/**
 * Builds {@link HttpRequest} objects with authentication, versioning, and content-type headers.
 *
 * <p>Supports both API key ({@code Authorization: ApiKey}) and bearer token ({@code Authorization:
 * Bearer}) authentication.
 */
public final class HttpRequestBuilder {

  private static final String SDK_VERSION = "0.0.0";

  private final SwitchPostClientConfig config;

  public HttpRequestBuilder(SwitchPostClientConfig config) {
    this.config = config;
  }

  /** Build a GET request with optional query parameters. */
  public HttpRequest get(String path, Map<String, String> queryParams) {
    return baseBuilder(path, queryParams).GET().build();
  }

  /** Build a POST request with a JSON body. */
  public HttpRequest post(String path, String jsonBody) {
    return baseBuilder(path, Map.of()).POST(HttpRequest.BodyPublishers.ofString(jsonBody)).build();
  }

  /** Build a PUT request with a JSON body. */
  public HttpRequest put(String path, String jsonBody) {
    return baseBuilder(path, Map.of()).PUT(HttpRequest.BodyPublishers.ofString(jsonBody)).build();
  }

  /** Build a PATCH request with a JSON body. */
  public HttpRequest patch(String path, String jsonBody) {
    return baseBuilder(path, Map.of())
        .method("PATCH", HttpRequest.BodyPublishers.ofString(jsonBody))
        .build();
  }

  /** Build a DELETE request. */
  public HttpRequest delete(String path) {
    return baseBuilder(path, Map.of()).DELETE().build();
  }

  private HttpRequest.Builder baseBuilder(String path, Map<String, String> queryParams) {
    HttpRequest.Builder builder =
        HttpRequest.newBuilder()
            .uri(buildUri(path, queryParams))
            .header("SwitchPost-Version", config.version())
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .header("User-Agent", "switchpost-java/" + SDK_VERSION)
            .timeout(config.timeout());

    if (config.apiKey() != null) {
      builder.header("Authorization", "ApiKey " + config.apiKey());
    } else if (config.accessToken() != null) {
      builder.header("Authorization", "Bearer " + config.accessToken());
    }

    return builder;
  }

  private URI buildUri(String path, Map<String, String> queryParams) {
    StringBuilder sb = new StringBuilder(config.baseUrl());
    sb.append(path);
    if (queryParams != null && !queryParams.isEmpty()) {
      sb.append('?');
      boolean first = true;
      for (var entry : queryParams.entrySet()) {
        if (!first) {
          sb.append('&');
        }
        sb.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8));
        sb.append('=');
        sb.append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
        first = false;
      }
    }
    return URI.create(sb.toString());
  }
}
