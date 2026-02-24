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

/** Policy bindings API resource. */
public final class BindingsResource {

  private final HttpClient httpClient;
  private final HttpRequestBuilder requestBuilder;
  private final ResponseHandler responseHandler;

  public BindingsResource(
      HttpClient httpClient, HttpRequestBuilder requestBuilder, ResponseHandler responseHandler) {
    this.httpClient = httpClient;
    this.requestBuilder = requestBuilder;
    this.responseHandler = responseHandler;
  }

  /** List policy bindings for a principal. */
  public ItemsResponse<PolicyBinding> listForPrincipal(String principalId) {
    HttpRequest request = requestBuilder.get("/principals/" + principalId + "/bindings", Map.of());
    HttpResponse<String> response = send(request);
    JavaType type =
        JsonMapper.instance()
            .getTypeFactory()
            .constructParametricType(ItemsResponse.class, PolicyBinding.class);
    return responseHandler.parseResponse(response, type);
  }

  /** Create a policy binding for a principal. */
  public PolicyBinding createForPrincipal(String principalId, CreateBindingParams params) {
    String json = serializeCreateParams(params);
    HttpRequest request = requestBuilder.post("/principals/" + principalId + "/bindings", json);
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, PolicyBinding.class);
  }

  /** Delete a policy binding. */
  public void delete(String bindingId) {
    HttpRequest request = requestBuilder.delete("/bindings/" + bindingId);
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

  private String serializeCreateParams(CreateBindingParams params) {
    try {
      var body = new LinkedHashMap<String, Object>();
      body.put("role", params.role());
      body.put("resource_type", params.resourceType());
      body.put("resource_id", params.resourceId());
      return JsonMapper.instance().writeValueAsString(body);
    } catch (Exception e) {
      throw new SwitchPostException("Failed to serialize request: " + e.getMessage(), e);
    }
  }
}
