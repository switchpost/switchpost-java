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

/** Runs API resource. */
public final class RunsResource {

  private final HttpClient httpClient;
  private final HttpRequestBuilder requestBuilder;
  private final ResponseHandler responseHandler;

  public RunsResource(
      HttpClient httpClient, HttpRequestBuilder requestBuilder, ResponseHandler responseHandler) {
    this.httpClient = httpClient;
    this.requestBuilder = requestBuilder;
    this.responseHandler = responseHandler;
  }

  /** List runs for a task with cursor pagination. */
  public CursorListResponse<TaskRun> list(String taskId, CursorListParams params) {
    HttpRequest request = requestBuilder.get("/tasks/" + taskId + "/runs", params.toQueryParams());
    HttpResponse<String> response = send(request);
    JavaType type =
        JsonMapper.instance()
            .getTypeFactory()
            .constructParametricType(CursorListResponse.class, TaskRun.class);
    return responseHandler.parseResponse(response, type);
  }

  /** List runs for a task with default parameters. */
  public CursorListResponse<TaskRun> list(String taskId) {
    return list(taskId, CursorListParams.builder().build());
  }

  /** Get a single run by ID. */
  public TaskRun get(String runId) {
    HttpRequest request = requestBuilder.get("/runs/" + runId, Map.of());
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, TaskRun.class);
  }

  /** Cancel a running task run. */
  public TaskRun cancel(String runId) {
    HttpRequest request = requestBuilder.post("/runs/" + runId + "/cancel", "{}");
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, TaskRun.class);
  }

  /** Retry a failed run. */
  public TaskRun retry(String runId) {
    HttpRequest request = requestBuilder.post("/runs/" + runId + "/retry", "{}");
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, TaskRun.class);
  }

  /** Get result metadata for a completed run. */
  public TaskResultMeta getResult(String runId) {
    HttpRequest request = requestBuilder.get("/runs/" + runId + "/result", Map.of());
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, TaskResultMeta.class);
  }

  /** Auto-paginating iterable that fetches all pages lazily. */
  public Iterable<TaskRun> listAutoPaging(String taskId, CursorListParams params) {
    return () -> new CursorPagingIterator<>(params, p -> list(taskId, p));
  }

  /** Auto-paginating iterable with default parameters. */
  public Iterable<TaskRun> listAutoPaging(String taskId) {
    return listAutoPaging(taskId, CursorListParams.builder().build());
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
