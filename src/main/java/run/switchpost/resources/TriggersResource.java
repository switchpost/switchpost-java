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
import run.switchpost.internal.HttpRequestBuilder;
import run.switchpost.internal.JsonMapper;
import run.switchpost.internal.ResponseHandler;
import run.switchpost.models.*;

/** Triggers API resource. */
public final class TriggersResource {

  private final HttpClient httpClient;
  private final HttpRequestBuilder requestBuilder;
  private final ResponseHandler responseHandler;

  public TriggersResource(
      HttpClient httpClient, HttpRequestBuilder requestBuilder, ResponseHandler responseHandler) {
    this.httpClient = httpClient;
    this.requestBuilder = requestBuilder;
    this.responseHandler = responseHandler;
  }

  /** List triggers for a task. */
  public ItemsResponse<Trigger> list(String taskId) {
    HttpRequest request = requestBuilder.get("/tasks/" + taskId + "/triggers", Map.of());
    HttpResponse<String> response = send(request);
    JavaType type =
        JsonMapper.instance()
            .getTypeFactory()
            .constructParametricType(ItemsResponse.class, Trigger.class);
    return responseHandler.parseResponse(response, type);
  }

  /** Get a single trigger by ID. */
  public Trigger get(String taskId, String triggerId) {
    HttpRequest request =
        requestBuilder.get("/tasks/" + taskId + "/triggers/" + triggerId, Map.of());
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, Trigger.class);
  }

  /** Create a new trigger for a task. */
  public Trigger create(String taskId, CreateTriggerParams params) {
    String json = serializeCreateParams(params);
    HttpRequest request = requestBuilder.post("/tasks/" + taskId + "/triggers", json);
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, Trigger.class);
  }

  /** Update an existing trigger. */
  public Trigger update(String taskId, String triggerId, UpdateTriggerParams params) {
    String json = serializeUpdateParams(params);
    HttpRequest request = requestBuilder.patch("/tasks/" + taskId + "/triggers/" + triggerId, json);
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, Trigger.class);
  }

  /** Delete a trigger. */
  public void delete(String taskId, String triggerId) {
    HttpRequest request = requestBuilder.delete("/tasks/" + taskId + "/triggers/" + triggerId);
    HttpResponse<String> response = send(request);
    responseHandler.parseEmptyResponse(response);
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

  private String serializeCreateParams(CreateTriggerParams params) {
    try {
      var body = new LinkedHashMap<String, Object>();
      body.put("name", params.name());
      body.put("type", params.type());
      if (params.schedule() != null) body.put("schedule", params.schedule());
      if (params.timezone() != null) body.put("timezone", params.timezone());
      if (params.sourceTaskId() != null) body.put("source_task_id", params.sourceTaskId());
      if (params.onStatus() != null) body.put("on_status", params.onStatus());
      if (params.enabled() != null) body.put("enabled", params.enabled());
      if (params.forwardResult() != null) body.put("forward_result", params.forwardResult());
      if (params.defaultPayload() != null) body.put("default_payload", params.defaultPayload());
      return JsonMapper.instance().writeValueAsString(body);
    } catch (Exception e) {
      throw new SwitchPostException("Failed to serialize request: " + e.getMessage(), e);
    }
  }

  private String serializeUpdateParams(UpdateTriggerParams params) {
    try {
      var body = new LinkedHashMap<String, Object>();
      if (params.name() != null) body.put("name", params.name());
      if (params.schedule() != null) body.put("schedule", params.schedule());
      if (params.timezone() != null) body.put("timezone", params.timezone());
      if (params.sourceTaskId() != null) body.put("source_task_id", params.sourceTaskId());
      if (params.onStatus() != null) body.put("on_status", params.onStatus());
      if (params.enabled() != null) body.put("enabled", params.enabled());
      if (params.forwardResult() != null) body.put("forward_result", params.forwardResult());
      if (params.defaultPayload() != null) body.put("default_payload", params.defaultPayload());
      return JsonMapper.instance().writeValueAsString(body);
    } catch (Exception e) {
      throw new SwitchPostException("Failed to serialize request: " + e.getMessage(), e);
    }
  }
}
