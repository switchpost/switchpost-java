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

package run.switchpost.e2e;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import run.switchpost.errors.ApiException;
import run.switchpost.internal.JsonMapper;
import run.switchpost.models.ErrorResponse;

/**
 * Sends raw HTTP requests bypassing the SDK builder validation. Used by e2e steps that test
 * server-side validation (e.g., creating a task without required fields).
 */
final class RawRequest {

  private static final HttpClient HTTP_CLIENT =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(30)).build();

  private RawRequest() {}

  /**
   * Send a raw HTTP request and populate the ScenarioContext with the response status and error
   * details.
   */
  static void send(ScenarioContext ctx, String method, String path, String jsonBody) {
    try {
      String baseUrl = ctx.client.config().baseUrl();
      HttpRequest.Builder builder =
          HttpRequest.newBuilder()
              .uri(URI.create(baseUrl + path))
              .header("Content-Type", "application/json")
              .header("Accept", "application/json")
              .header("SwitchPost-Version", ctx.client.config().version());

      if (ctx.client.config().apiKey() != null) {
        builder.header("Authorization", "ApiKey " + ctx.client.config().apiKey());
      } else if (ctx.client.config().accessToken() != null) {
        builder.header("Authorization", "Bearer " + ctx.client.config().accessToken());
      }

      HttpRequest request =
          builder.method(method, HttpRequest.BodyPublishers.ofString(jsonBody)).build();
      HttpResponse<String> response =
          HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

      ctx.lastStatusCode = response.statusCode();

      if (response.statusCode() >= 400) {
        ErrorResponse errorResponse = tryParseError(response.body());
        String message =
            errorResponse != null ? errorResponse.detail() : "HTTP " + response.statusCode();
        String title = errorResponse != null ? errorResponse.title() : "Unknown Error";
        String type = errorResponse != null ? errorResponse.type() : "about:blank";
        String instance = errorResponse != null ? errorResponse.instance() : null;
        List<ErrorResponse.ErrorDetail> errors =
            errorResponse != null ? errorResponse.errors() : null;

        ApiException apiException =
            new ApiException(message, response.statusCode(), title, type, instance, errors);
        ctx.lastError = apiException;
        ctx.errorResponse.put("status", response.statusCode());
        ctx.errorResponse.put("title", title);
        ctx.errorResponse.put("detail", message);
        ctx.errorResponse.put("errors", errors);
        ctx.errorResponse.put("type", type);
      } else {
        ctx.lastError = null;
        ctx.errorResponse.clear();
      }
    } catch (Exception e) {
      ctx.lastError = e;
      ctx.lastStatusCode = 500;
    }
  }

  private static ErrorResponse tryParseError(String body) {
    try {
      ObjectMapper mapper = JsonMapper.instance();
      return mapper.readValue(body, ErrorResponse.class);
    } catch (Exception e) {
      return null;
    }
  }
}
