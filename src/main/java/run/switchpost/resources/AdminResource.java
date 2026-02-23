package run.switchpost.resources;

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

/** Admin API resource (system-level operations). */
public final class AdminResource {

  private final HttpClient httpClient;
  private final HttpRequestBuilder requestBuilder;
  private final ResponseHandler responseHandler;

  public AdminResource(
      HttpClient httpClient, HttpRequestBuilder requestBuilder, ResponseHandler responseHandler) {
    this.httpClient = httpClient;
    this.requestBuilder = requestBuilder;
    this.responseHandler = responseHandler;
  }

  /** Get system settings (admin only). */
  public SystemSettings getSettings() {
    HttpRequest request = requestBuilder.get("/admin/settings", Map.of());
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, SystemSettings.class);
  }

  /** Update system settings (admin only). */
  public SystemSettings updateSettings(SystemSettings settings) {
    try {
      String json = JsonMapper.instance().writeValueAsString(settings);
      HttpRequest request = requestBuilder.put("/admin/settings", json);
      HttpResponse<String> response = send(request);
      return responseHandler.parseResponse(response, SystemSettings.class);
    } catch (SwitchPostException e) {
      throw e;
    } catch (Exception e) {
      throw new SwitchPostException("Failed to serialize request: " + e.getMessage(), e);
    }
  }

  /** Create a new tenant (admin only). */
  public CreateTenantResponse createTenant(CreateTenantParams params) {
    String json = serializeCreateTenantParams(params);
    HttpRequest request = requestBuilder.post("/admin/tenants", json);
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, CreateTenantResponse.class);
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

  private String serializeCreateTenantParams(CreateTenantParams params) {
    try {
      var body = new LinkedHashMap<String, Object>();
      body.put("name", params.name());
      body.put("display_name", params.displayName());
      return JsonMapper.instance().writeValueAsString(body);
    } catch (Exception e) {
      throw new SwitchPostException("Failed to serialize request: " + e.getMessage(), e);
    }
  }
}
