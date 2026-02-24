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

package run.switchpost.errors;

import java.util.List;
import run.switchpost.models.ErrorResponse;

/**
 * Exception representing an HTTP error response from the SwitchPost API.
 *
 * <p>SwitchPost uses RFC 7807 Problem Details format for error responses.
 */
public class ApiException extends SwitchPostException {

  private final int statusCode;
  private final String title;
  private final String type;
  private final String instance;
  private final List<ErrorResponse.ErrorDetail> errors;

  public ApiException(
      String message,
      int statusCode,
      String title,
      String type,
      String instance,
      List<ErrorResponse.ErrorDetail> errors) {
    super(message);
    this.statusCode = statusCode;
    this.title = title;
    this.type = type;
    this.instance = instance;
    this.errors = errors;
  }

  /** HTTP status code of the error response. */
  public int getStatusCode() {
    return statusCode;
  }

  /** Short, human-readable summary of the problem type. */
  public String getTitle() {
    return title;
  }

  /** URI reference to human-readable documentation for the error. */
  public String getType() {
    return type;
  }

  /** URI reference identifying the specific occurrence of the problem. */
  public String getInstance() {
    return instance;
  }

  /** Granular sub-errors, typically from validation failures. */
  public List<ErrorResponse.ErrorDetail> getErrors() {
    return errors;
  }
}
