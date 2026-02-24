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

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.http.HttpResponse;
import run.switchpost.errors.*;
import run.switchpost.models.ErrorResponse;

/** Parses HTTP responses and dispatches to the correct exception type on errors. */
public final class ResponseHandler {

  private final ObjectMapper mapper = JsonMapper.instance();

  /** Parse a successful response body into the given class type. */
  public <T> T parseResponse(HttpResponse<String> response, Class<T> type) {
    handleErrors(response);
    try {
      return mapper.readValue(response.body(), type);
    } catch (Exception e) {
      throw new SwitchPostException("Failed to parse response: " + e.getMessage(), e);
    }
  }

  /** Parse a successful response body using a Jackson JavaType (for generics). */
  public <T> T parseResponse(HttpResponse<String> response, JavaType javaType) {
    handleErrors(response);
    try {
      return mapper.readValue(response.body(), javaType);
    } catch (Exception e) {
      throw new SwitchPostException("Failed to parse response: " + e.getMessage(), e);
    }
  }

  /** Validate a 204 No Content response. */
  public void parseEmptyResponse(HttpResponse<String> response) {
    handleErrors(response);
  }

  private void handleErrors(HttpResponse<String> response) {
    int status = response.statusCode();
    if (status >= 200 && status < 300) {
      return;
    }

    ErrorResponse errorResponse = tryParseError(response.body());
    String message = errorResponse != null ? errorResponse.detail() : "HTTP " + status;
    String title = errorResponse != null ? errorResponse.title() : "Unknown Error";
    String type = errorResponse != null ? errorResponse.type() : "about:blank";
    String instance = errorResponse != null ? errorResponse.instance() : null;
    var errors = errorResponse != null ? errorResponse.errors() : null;

    throw switch (status) {
      case 400 -> new BadRequestException(message, status, title, type, instance, errors);
      case 401 -> new AuthenticationException(message, status, title, type, instance, errors);
      case 403 -> new PermissionDeniedException(message, status, title, type, instance, errors);
      case 404 -> new NotFoundException(message, status, title, type, instance, errors);
      case 409 -> new ConflictException(message, status, title, type, instance, errors);
      case 422 -> new UnprocessableEntityException(message, status, title, type, instance, errors);
      case 429 -> new RateLimitException(message, status, title, type, instance, errors);
      default -> {
        if (status >= 500) {
          yield new InternalServerException(message, status, title, type, instance, errors);
        }
        yield new ApiException(message, status, title, type, instance, errors);
      }
    };
  }

  private ErrorResponse tryParseError(String body) {
    try {
      return mapper.readValue(body, ErrorResponse.class);
    } catch (Exception e) {
      return null;
    }
  }
}
