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

package run.switchpost.resources;

import com.fasterxml.jackson.databind.JavaType;
import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import run.switchpost.errors.SwitchPostException;
import run.switchpost.internal.CursorPagingIterator;
import run.switchpost.internal.HttpRequestBuilder;
import run.switchpost.internal.JsonMapper;
import run.switchpost.internal.ResponseHandler;
import run.switchpost.models.*;

/** Attempts API resource. */
public final class AttemptsResource {

  private final HttpClient httpClient;
  private final HttpRequestBuilder requestBuilder;
  private final ResponseHandler responseHandler;

  public AttemptsResource(
      HttpClient httpClient, HttpRequestBuilder requestBuilder, ResponseHandler responseHandler) {
    this.httpClient = httpClient;
    this.requestBuilder = requestBuilder;
    this.responseHandler = responseHandler;
  }

  /** List attempts for a run with cursor pagination. */
  public CursorListResponse<TaskRunAttempt> list(String runId, CursorListParams params) {
    HttpRequest request =
        requestBuilder.get("/runs/" + runId + "/attempts", params.toQueryParams());
    HttpResponse<String> response = send(request);
    JavaType type =
        JsonMapper.instance()
            .getTypeFactory()
            .constructParametricType(CursorListResponse.class, TaskRunAttempt.class);
    return responseHandler.parseResponse(response, type);
  }

  /** List attempts for a run with default parameters. */
  public CursorListResponse<TaskRunAttempt> list(String runId) {
    return list(runId, CursorListParams.builder().build());
  }

  /** Get a single attempt by ID. */
  public TaskRunAttempt get(String runId, String attemptId) {
    HttpRequest request = requestBuilder.get("/runs/" + runId + "/attempts/" + attemptId, Map.of());
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, TaskRunAttempt.class);
  }

  /** Auto-paginating iterable that fetches all pages lazily. */
  public Iterable<TaskRunAttempt> listAutoPaging(String runId, CursorListParams params) {
    return () -> new CursorPagingIterator<>(params, p -> list(runId, p));
  }

  /** Auto-paginating iterable with default parameters. */
  public Iterable<TaskRunAttempt> listAutoPaging(String runId) {
    return listAutoPaging(runId, CursorListParams.builder().build());
  }

  private HttpResponse<String> send(HttpRequest request) {
    try {
      return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    } catch (IOException e) {
      throw new SwitchPostException("Request failed: " + e.getMessage(), e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new SwitchPostException("Request interrupted", e);
    }
  }
}
