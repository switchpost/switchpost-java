package run.switchpost.resources;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import run.switchpost.errors.SwitchPostException;
import run.switchpost.internal.HttpRequestBuilder;
import run.switchpost.internal.JsonMapper;
import run.switchpost.internal.ResponseHandler;
import run.switchpost.models.TenantSettings;

/** Tenant settings API resource. */
public final class SettingsResource {

  private static final String PATH = "/settings";

  private final HttpClient httpClient;
  private final HttpRequestBuilder requestBuilder;
  private final ResponseHandler responseHandler;

  public SettingsResource(
      HttpClient httpClient, HttpRequestBuilder requestBuilder, ResponseHandler responseHandler) {
    this.httpClient = httpClient;
    this.requestBuilder = requestBuilder;
    this.responseHandler = responseHandler;
  }

  /** Get tenant settings. */
  public TenantSettings get() {
    HttpRequest request = requestBuilder.get(PATH, Map.of());
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, TenantSettings.class);
  }

  /** Update tenant settings. */
  public TenantSettings update(TenantSettings settings) {
    try {
      String json = JsonMapper.instance().writeValueAsString(settings);
      HttpRequest request = requestBuilder.put(PATH, json);
      HttpResponse<String> response = send(request);
      return responseHandler.parseResponse(response, TenantSettings.class);
    } catch (SwitchPostException e) {
      throw e;
    } catch (Exception e) {
      throw new SwitchPostException("Failed to serialize request: " + e.getMessage(), e);
    }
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
