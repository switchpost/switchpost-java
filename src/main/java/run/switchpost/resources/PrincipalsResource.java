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

/** Principals API resource. */
public final class PrincipalsResource {

  private static final String PATH = "/principals";

  private final HttpClient httpClient;
  private final HttpRequestBuilder requestBuilder;
  private final ResponseHandler responseHandler;

  public PrincipalsResource(
      HttpClient httpClient, HttpRequestBuilder requestBuilder, ResponseHandler responseHandler) {
    this.httpClient = httpClient;
    this.requestBuilder = requestBuilder;
    this.responseHandler = responseHandler;
  }

  /** List principals with optional pagination. */
  public ListResponse<Principal> list(ListParams params) {
    HttpRequest request = requestBuilder.get(PATH, params.toQueryParams());
    HttpResponse<String> response = send(request);
    JavaType type =
        JsonMapper.instance()
            .getTypeFactory()
            .constructParametricType(ListResponse.class, Principal.class);
    return responseHandler.parseResponse(response, type);
  }

  /** List principals with default parameters. */
  public ListResponse<Principal> list() {
    return list(ListParams.builder().build());
  }

  /** Get a single principal by ID. */
  public Principal get(String principalId) {
    HttpRequest request = requestBuilder.get(PATH + "/" + principalId, Map.of());
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, Principal.class);
  }

  /** Create a new principal. */
  public CreatePrincipalResponse create(CreatePrincipalParams params) {
    String json = serializeCreateParams(params);
    HttpRequest request = requestBuilder.post(PATH, json);
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, CreatePrincipalResponse.class);
  }

  /** Delete a principal. */
  public void delete(String principalId) {
    HttpRequest request = requestBuilder.delete(PATH + "/" + principalId);
    HttpResponse<String> response = send(request);
    responseHandler.parseEmptyResponse(response);
  }

  /** Auto-paginating iterable that fetches all pages lazily. */
  public Iterable<Principal> listAutoPaging(ListParams params) {
    return () -> new AutoPagingIterator<>(params, this::list);
  }

  /** Auto-paginating iterable with default parameters. */
  public Iterable<Principal> listAutoPaging() {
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

  private String serializeCreateParams(CreatePrincipalParams params) {
    try {
      var body = new LinkedHashMap<String, Object>();
      body.put("type", params.type());
      body.put("name", params.name());
      if (params.email() != null) body.put("email", params.email());
      if (params.oauthProvider() != null) body.put("oauth_provider", params.oauthProvider());
      if (params.oauthSubject() != null) body.put("oauth_subject", params.oauthSubject());
      if (params.expiresAt() != null) body.put("expires_at", params.expiresAt().toString());
      return JsonMapper.instance().writeValueAsString(body);
    } catch (Exception e) {
      throw new SwitchPostException("Failed to serialize request: " + e.getMessage(), e);
    }
  }
}
