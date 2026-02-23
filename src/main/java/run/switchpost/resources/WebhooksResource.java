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

/** Webhooks API resource. */
public final class WebhooksResource {

  private final HttpClient httpClient;
  private final HttpRequestBuilder requestBuilder;
  private final ResponseHandler responseHandler;

  public WebhooksResource(
      HttpClient httpClient, HttpRequestBuilder requestBuilder, ResponseHandler responseHandler) {
    this.httpClient = httpClient;
    this.requestBuilder = requestBuilder;
    this.responseHandler = responseHandler;
  }

  /** List webhooks for a run. */
  public ItemsResponse<Webhook> list(String runId) {
    HttpRequest request = requestBuilder.get("/runs/" + runId + "/webhooks", Map.of());
    HttpResponse<String> response = send(request);
    JavaType type =
        JsonMapper.instance()
            .getTypeFactory()
            .constructParametricType(ItemsResponse.class, Webhook.class);
    return responseHandler.parseResponse(response, type);
  }

  /** Create a webhook for a run. */
  public Webhook create(String runId, CreateWebhookParams params) {
    String json = serializeCreateParams(params);
    HttpRequest request = requestBuilder.post("/runs/" + runId + "/webhooks", json);
    HttpResponse<String> response = send(request);
    return responseHandler.parseResponse(response, Webhook.class);
  }

  /** Delete a webhook. */
  public void delete(String runId, String webhookId) {
    HttpRequest request = requestBuilder.delete("/runs/" + runId + "/webhooks/" + webhookId);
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

  private String serializeCreateParams(CreateWebhookParams params) {
    try {
      var body = new LinkedHashMap<String, Object>();
      body.put("url", params.url());
      if (params.secret() != null) body.put("secret", params.secret());
      return JsonMapper.instance().writeValueAsString(body);
    } catch (Exception e) {
      throw new SwitchPostException("Failed to serialize request: " + e.getMessage(), e);
    }
  }
}
