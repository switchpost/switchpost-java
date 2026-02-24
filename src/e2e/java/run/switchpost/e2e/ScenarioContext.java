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

package run.switchpost.e2e;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import run.switchpost.SwitchPostClient;
import run.switchpost.models.*;

/** Shared state between step definition classes, injected via PicoContainer. */
public class ScenarioContext {

  // --- Client ---
  public SwitchPostClient client;
  public SwitchPostClient newClient;

  // --- Tasks ---
  public Task task;
  public String taskId = "";
  public Task firstCreatedTask;
  public String firstCreatedTaskId = "";
  public List<String> createdTaskIds = new ArrayList<>();

  // --- Triggers ---
  public Trigger trigger;
  public String triggerId = "";
  public String parentTaskId = "";
  public String sourceTaskId = "";
  public String newlyCreatedTaskId = "";

  // --- Runs ---
  public TaskRun run;
  public String runId = "";
  public TaskRun retriedRun;
  public String retryTaskId = "";
  public String resultTaskId = "";
  public String resultRunId = "";
  public CursorListResponse<TaskRun> runListResponse;
  public String nextCursor = "";
  public String newRunId = "";

  // --- Attempts ---
  public TaskRunAttempt attempt;
  public String attemptId = "";
  public CursorListResponse<TaskRunAttempt> attemptListResponse;
  public String attemptNextCursor = "";
  public String paginationTaskId = "";

  // --- Webhooks ---
  public Webhook webhook;
  public String webhookId = "";
  public String deletedWebhookId = "";

  // --- Principals ---
  public Principal principal;
  public String principalId = "";
  public CreatePrincipalResponse createPrincipalResponse;
  public String returnedApiKey = "";
  public ListResponse<Principal> principalListResponse;
  public List<String> createdPrincipalIds = new ArrayList<>();

  // --- Bindings ---
  public PolicyBinding binding;
  public String bindingId = "";
  public String deletedBindingId = "";
  public String newPrincipalId = "";
  public ItemsResponse<PolicyBinding> bindingListResponse;

  // --- Settings ---
  public TenantSettings settings;
  public TenantSettings savedSettings;

  // --- Task results ---
  public TaskResultMeta resultMeta;

  // --- Task list ---
  public ListResponse<Task> taskListResponse;

  // --- Trigger list ---
  public ItemsResponse<Trigger> triggerListResponse;

  // --- Webhook list ---
  public ItemsResponse<Webhook> webhookListResponse;

  // --- Error tracking ---
  public Exception lastError;
  public int lastStatusCode;
  public Map<String, Object> errorResponse = new HashMap<>();

  public ScenarioContext() {
    String baseUrl = System.getenv("SWITCHPOST_API_URL");
    if (baseUrl == null) baseUrl = "http://localhost:8080";
    String apiKey = System.getenv("SWITCHPOST_API_KEY");
    if (apiKey == null) apiKey = "";
    this.client =
        SwitchPostClient.builder()
            .apiKey(apiKey.isEmpty() ? "dummy" : apiKey)
            .baseUrl(baseUrl)
            .build();
  }
}
