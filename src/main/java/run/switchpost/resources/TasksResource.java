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
import java.util.LinkedHashMap;
import java.util.Map;
import run.switchpost.errors.SwitchPostException;
import run.switchpost.internal.AutoPagingIterator;
import run.switchpost.internal.HttpRequestBuilder;
import run.switchpost.internal.JsonMapper;
import run.switchpost.internal.ResponseHandler;
import run.switchpost.models.*;

/** Tasks API resource. */
public final class TasksResource {

  private static final String PATH = "/tasks";

  private final HttpClient httpClient;
  private final HttpRequestBuilder requestBuilder;
  private final ResponseHandler responseHandler;

  public TasksResource(
      HttpClient httpClient, HttpRequestBuilder requestBuilder, ResponseHandler responseHandler) {
    this.httpClient = httpClient;
    this.requestBuilder = requestBuilder;
    this.responseHandler = responseHandler;
  }

  /** List tasks with optional pagination. */
  public ListResponse<Task> list(ListParams params) {
    HttpRequest request = requestBuilder.get(PATH, params.toQueryParams());
    HttpResponse<String> response = send(request);
    JavaType type =
        JsonMapper.instance()
            .getTypeFactory()
            .constructParametricType(ListResponse.class, Task.class);
    return responseHandler.parseResponse(response, type);
  }

  /** List tasks with default parameters. */
  public ListResponse<Task> list() {
    return list(ListParams.builder().build());
  }

  /** Get a single task by ID. */
  public Task get(String taskId) {
    HttpRequest request = requestBuilder.get(PATH + "/" + taskId, Map.of());
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, Task.class);
  }

  /** Create a new task. */
  public Task create(CreateTaskParams params) {
    String json = serializeCreateParams(params);
    HttpRequest request = requestBuilder.post(PATH, json);
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, Task.class);
  }

  /** Update an existing task. */
  public Task update(String taskId, UpdateTaskParams params) {
    String json = serializeUpdateParams(params);
    HttpRequest request = requestBuilder.patch(PATH + "/" + taskId, json);
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, Task.class);
  }

  /** Delete a task. */
  public void delete(String taskId) {
    HttpRequest request = requestBuilder.delete(PATH + "/" + taskId);
    HttpResponse<String> response = send(request);
    responseHandler.parseEmptyResponse(response);
  }

  /** Submit a new run for a task. */
  public TaskRun submitRun(String taskId, SubmitRunParams params) {
    String json = serializeSubmitRunParams(params);
    HttpRequest request = requestBuilder.post(PATH + "/" + taskId + "/runs", json);
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, TaskRun.class);
  }

  /** Auto-paginating iterable that fetches all pages lazily. */
  public Iterable<Task> listAutoPaging(ListParams params) {
    return () -> new AutoPagingIterator<>(params, this::list);
  }

  /** Auto-paginating iterable with default parameters. */
  public Iterable<Task> listAutoPaging() {
    return listAutoPaging(ListParams.builder().build());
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

  private String serializeCreateParams(CreateTaskParams params) {
    try {
      var body = new LinkedHashMap<String, Object>();
      body.put("name", params.name());
      body.put("endpoint_url", params.endpointUrl());
      if (params.timeoutMs() != null) body.put("timeout_ms", params.timeoutMs());
      if (params.retryPolicy() != null) body.put("retry_policy", params.retryPolicy());
      if (params.successCodes() != null) body.put("success_codes", params.successCodes());
      if (params.permanentFailureCodes() != null)
        body.put("permanent_failure_codes", params.permanentFailureCodes());
      if (params.storeResponse() != null) body.put("store_response", params.storeResponse());
      if (params.resultTtlSeconds() != null)
        body.put("result_ttl_seconds", params.resultTtlSeconds());
      if (params.maxConcurrency() != null) body.put("max_concurrency", params.maxConcurrency());
      if (params.rateLimit() != null) body.put("rate_limit", params.rateLimit());
      return JsonMapper.instance().writeValueAsString(body);
    } catch (Exception e) {
      throw new SwitchPostException("Failed to serialize request: " + e.getMessage(), e);
    }
  }

  private String serializeUpdateParams(UpdateTaskParams params) {
    try {
      var body = new LinkedHashMap<String, Object>();
      if (params.endpointUrl() != null) body.put("endpoint_url", params.endpointUrl());
      if (params.timeoutMs() != null) body.put("timeout_ms", params.timeoutMs());
      if (params.retryPolicy() != null) body.put("retry_policy", params.retryPolicy());
      if (params.successCodes() != null) body.put("success_codes", params.successCodes());
      if (params.permanentFailureCodes() != null)
        body.put("permanent_failure_codes", params.permanentFailureCodes());
      if (params.storeResponse() != null) body.put("store_response", params.storeResponse());
      if (params.resultTtlSeconds() != null)
        body.put("result_ttl_seconds", params.resultTtlSeconds());
      if (params.maxConcurrency() != null) body.put("max_concurrency", params.maxConcurrency());
      if (params.rateLimit() != null) body.put("rate_limit", params.rateLimit());
      return JsonMapper.instance().writeValueAsString(body);
    } catch (Exception e) {
      throw new SwitchPostException("Failed to serialize request: " + e.getMessage(), e);
    }
  }

  private String serializeSubmitRunParams(SubmitRunParams params) {
    try {
      var body = new LinkedHashMap<String, Object>();
      if (params.payload() != null) body.put("payload", params.payload());
      if (params.webhookUrl() != null) body.put("webhook_url", params.webhookUrl());
      return JsonMapper.instance().writeValueAsString(body);
    } catch (Exception e) {
      throw new SwitchPostException("Failed to serialize request: " + e.getMessage(), e);
    }
  }
}
