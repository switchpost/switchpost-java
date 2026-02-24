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

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import java.util.Map;
import run.switchpost.SwitchPostClient;
import run.switchpost.errors.ApiException;
import run.switchpost.models.*;

/** Step definitions for Background / Given steps shared across features. */
public class GivenSteps {

  private final ScenarioContext ctx;

  public GivenSteps(ScenarioContext ctx) {
    this.ctx = ctx;
  }

  @Given("a SwitchPost client with valid credentials")
  public void clientWithValidCredentials() {
    // Already set up in ScenarioContext constructor
    assertThat(ctx.client).isNotNull();
  }

  @Given("a SwitchPost client with no credentials")
  public void clientWithNoCredentials() {
    String baseUrl = System.getenv("SWITCHPOST_API_URL");
    if (baseUrl == null) baseUrl = "http://localhost:8080";
    // Build a client with a dummy key so the builder doesn't fail,
    // then override with a new client that sends no auth header.
    // Since the builder requires auth, we use a placeholder that will be rejected.
    ctx.client =
        SwitchPostClient.builder().apiKey("no-credentials-placeholder").baseUrl(baseUrl).build();
  }

  @Given("a SwitchPost client with API key {string}")
  public void clientWithApiKey(String apiKey) {
    String baseUrl = System.getenv("SWITCHPOST_API_URL");
    if (baseUrl == null) baseUrl = "http://localhost:8080";
    ctx.client = SwitchPostClient.builder().apiKey(apiKey).baseUrl(baseUrl).build();
  }

  @Given("a task exists with the following properties:")
  public void taskExistsWithProperties(DataTable dataTable) {
    Map<String, String> props = dataTable.asMap();
    CreateTaskParams.Builder builder =
        CreateTaskParams.builder().name(props.get("name")).endpointUrl(props.get("endpoint_url"));
    if (props.containsKey("timeout_ms")) {
      builder.timeoutMs(Long.parseLong(props.get("timeout_ms")));
    }
    if (props.containsKey("store_response")) {
      builder.storeResponse(Boolean.parseBoolean(props.get("store_response")));
    }
    try {
      ctx.task = ctx.client.tasks().create(builder.build());
      ctx.taskId = ctx.task.id();
      ctx.createdTaskIds.add(ctx.task.id());
      // If parentTaskId is already set (from Background), this is a scenario-level task.
      // Store as all special task aliases so "retry task"/"result task"/"pagination task" steps
      // work.
      if (ctx.parentTaskId.isEmpty()) {
        ctx.parentTaskId = ctx.task.id();
      } else {
        ctx.retryTaskId = ctx.task.id();
        ctx.resultTaskId = ctx.task.id();
        ctx.paginationTaskId = ctx.task.id();
        ctx.newlyCreatedTaskId = ctx.task.id();
      }
      ctx.lastError = null;
      ctx.lastStatusCode = 201;
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @Given("another task exists with the following properties:")
  public void anotherTaskExistsWithProperties(DataTable dataTable) {
    Map<String, String> props = dataTable.asMap();
    CreateTaskParams.Builder builder =
        CreateTaskParams.builder().name(props.get("name")).endpointUrl(props.get("endpoint_url"));
    try {
      Task sourceTask = ctx.client.tasks().create(builder.build());
      ctx.sourceTaskId = sourceTask.id();
      ctx.createdTaskIds.add(sourceTask.id());
      ctx.lastError = null;
      ctx.lastStatusCode = 201;
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @Given("a principal exists with the following properties:")
  public void principalExistsWithProperties(DataTable dataTable) {
    Map<String, String> props = dataTable.asMap();
    CreatePrincipalParams.Builder builder =
        CreatePrincipalParams.builder().type(props.get("type")).name(props.get("name"));
    if (props.containsKey("email")) builder.email(props.get("email"));
    try {
      ctx.createPrincipalResponse = ctx.client.principals().create(builder.build());
      ctx.principal = ctx.createPrincipalResponse.principal();
      ctx.principalId = ctx.principal.id();
      ctx.createdPrincipalIds.add(ctx.principal.id());
      ctx.lastError = null;
      ctx.lastStatusCode = 201;
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @Given("another principal exists with the following properties:")
  public void anotherPrincipalExistsWithProperties(DataTable dataTable) {
    Map<String, String> props = dataTable.asMap();
    CreatePrincipalParams.Builder builder =
        CreatePrincipalParams.builder().type(props.get("type")).name(props.get("name"));
    try {
      CreatePrincipalResponse resp = ctx.client.principals().create(builder.build());
      ctx.newPrincipalId = resp.principal().id();
      ctx.createdPrincipalIds.add(resp.principal().id());
      ctx.lastError = null;
      ctx.lastStatusCode = 201;
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @Given("a run has been submitted for the task")
  public void runSubmittedForTask() {
    try {
      ctx.run = ctx.client.tasks().submitRun(ctx.taskId, SubmitRunParams.builder().build());
      ctx.runId = ctx.run.id();
      ctx.lastError = null;
      ctx.lastStatusCode = 202;
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @Given("another run has been submitted for the task")
  public void anotherRunSubmittedForTask() {
    try {
      TaskRun newRun = ctx.client.tasks().submitRun(ctx.taskId, SubmitRunParams.builder().build());
      ctx.newRunId = newRun.id();
      ctx.lastError = null;
      ctx.lastStatusCode = 202;
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }
}
