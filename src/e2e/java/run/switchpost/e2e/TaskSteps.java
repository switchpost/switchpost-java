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

import com.fasterxml.jackson.core.type.TypeReference;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import run.switchpost.errors.ApiException;
import run.switchpost.internal.JsonMapper;
import run.switchpost.models.*;

/** Step definitions for Task management feature. */
public class TaskSteps {

  private final ScenarioContext ctx;
  private RetryPolicy pendingRetryPolicy;
  private RateLimit pendingRateLimit;

  public TaskSteps(ScenarioContext ctx) {
    this.ctx = ctx;
  }

  // --- When steps ---

  @When("I create a task with the following properties:")
  public void createTaskWithProperties(DataTable dataTable) {
    Map<String, String> props = dataTable.asMap();
    String name = props.get("name");
    String endpointUrl = props.get("endpoint_url");

    // If a required field is missing, bypass the builder and send a raw request
    // so that we get the server-side validation error (422) with error details.
    if (name == null || endpointUrl == null) {
      createTaskRaw(props);
      return;
    }

    try {
      CreateTaskParams.Builder builder =
          CreateTaskParams.builder().name(name).endpointUrl(endpointUrl);
      if (props.containsKey("timeout_ms")) {
        builder.timeoutMs(Long.parseLong(props.get("timeout_ms")));
      }
      if (props.containsKey("max_concurrency")) {
        builder.maxConcurrency(Long.parseLong(props.get("max_concurrency")));
      }
      if (props.containsKey("store_response")) {
        builder.storeResponse(Boolean.parseBoolean(props.get("store_response")));
      }
      if (props.containsKey("result_ttl_seconds")) {
        builder.resultTtlSeconds(Long.parseLong(props.get("result_ttl_seconds")));
      }
      if (props.containsKey("success_codes")) {
        List<Long> codes =
            JsonMapper.instance()
                .readValue(props.get("success_codes"), new TypeReference<List<Long>>() {});
        builder.successCodes(codes);
      }
      if (props.containsKey("permanent_failure_codes")) {
        List<Long> codes =
            JsonMapper.instance()
                .readValue(
                    props.get("permanent_failure_codes"), new TypeReference<List<Long>>() {});
        builder.permanentFailureCodes(codes);
      }

      // Apply pending retry policy / rate limit if set
      if (pendingRetryPolicy != null) {
        builder.retryPolicy(pendingRetryPolicy);
        pendingRetryPolicy = null;
      }
      if (pendingRateLimit != null) {
        builder.rateLimit(pendingRateLimit);
        pendingRateLimit = null;
      }

      ctx.task = ctx.client.tasks().create(builder.build());
      ctx.taskId = ctx.task.id();
      ctx.createdTaskIds.add(ctx.task.id());

      // Track first created task for duplicate-name scenarios
      if (ctx.firstCreatedTask == null) {
        ctx.firstCreatedTask = ctx.task;
        ctx.firstCreatedTaskId = ctx.task.id();
      }

      ctx.lastError = null;
      ctx.lastStatusCode = 201;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
      ctx.errorResponse.put("status", e.getStatusCode());
      ctx.errorResponse.put("title", e.getTitle());
      ctx.errorResponse.put("detail", e.getMessage());
      ctx.errorResponse.put("errors", e.getErrors());
      ctx.errorResponse.put("type", e.getType());
    } catch (Exception e) {
      ctx.lastError = e;
      ctx.lastStatusCode = 500;
    }
  }

  /**
   * Send a raw POST to /tasks with whatever fields are provided, bypassing SDK builder validation
   * so that the server returns a proper 422 with error details.
   */
  private void createTaskRaw(Map<String, String> props) {
    try {
      var body = new LinkedHashMap<String, Object>();
      if (props.containsKey("name")) body.put("name", props.get("name"));
      if (props.containsKey("endpoint_url")) body.put("endpoint_url", props.get("endpoint_url"));
      if (props.containsKey("timeout_ms"))
        body.put("timeout_ms", Long.parseLong(props.get("timeout_ms")));
      String json = JsonMapper.instance().writeValueAsString(body);

      RawRequest.send(ctx, "POST", "/tasks", json);
    } catch (Exception e) {
      ctx.lastError = e;
      ctx.lastStatusCode = 500;
    }
  }

  @When("the task has a retry policy:")
  public void taskHasRetryPolicy(DataTable dataTable) {
    Map<String, String> props = dataTable.asMap();
    RetryPolicy policy =
        new RetryPolicy(
            Long.parseLong(props.get("max_attempts")),
            Long.parseLong(props.get("initial_delay_ms")),
            Double.parseDouble(props.get("multiplier")),
            Long.parseLong(props.get("max_delay_ms")));

    // If we already created the task (no pending create), update it
    if (ctx.task != null && ctx.lastStatusCode == 201) {
      try {
        ctx.task =
            ctx.client
                .tasks()
                .update(ctx.taskId, UpdateTaskParams.builder().retryPolicy(policy).build());
        ctx.lastError = null;
        ctx.lastStatusCode = 200;
        ctx.errorResponse.clear();
      } catch (ApiException e) {
        ctx.lastError = e;
        ctx.lastStatusCode = e.getStatusCode();
      }
    } else {
      pendingRetryPolicy = policy;
    }
  }

  @When("the task has a rate limit:")
  public void taskHasRateLimit(DataTable dataTable) {
    Map<String, String> props = dataTable.asMap();
    RateLimit limit = new RateLimit(Long.parseLong(props.get("max_per_second")));

    if (ctx.task != null && ctx.lastStatusCode == 201) {
      try {
        ctx.task =
            ctx.client
                .tasks()
                .update(ctx.taskId, UpdateTaskParams.builder().rateLimit(limit).build());
        ctx.lastError = null;
        ctx.lastStatusCode = 201;
        ctx.errorResponse.clear();
      } catch (ApiException e) {
        ctx.lastError = e;
        ctx.lastStatusCode = e.getStatusCode();
      }
    } else {
      pendingRateLimit = limit;
    }
  }

  @When("I get the task by its ID")
  public void getTaskById() {
    try {
      ctx.task = ctx.client.tasks().get(ctx.taskId);
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
      ctx.errorResponse.put("status", e.getStatusCode());
      ctx.errorResponse.put("title", e.getTitle());
      ctx.errorResponse.put("detail", e.getMessage());
      ctx.errorResponse.put("type", e.getType());
    }
  }

  @When("I get a task with ID {string}")
  public void getTaskWithId(String id) {
    try {
      ctx.task = ctx.client.tasks().get(id);
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
      ctx.errorResponse.put("status", e.getStatusCode());
      ctx.errorResponse.put("title", e.getTitle());
      ctx.errorResponse.put("detail", e.getMessage());
      ctx.errorResponse.put("type", e.getType());
      ctx.errorResponse.put("errors", e.getErrors());
    }
  }

  @When("I update the task with the following properties:")
  public void updateTaskWithProperties(DataTable dataTable) {
    Map<String, String> props = dataTable.asMap();
    UpdateTaskParams.Builder builder = UpdateTaskParams.builder();
    if (props.containsKey("endpoint_url")) builder.endpointUrl(props.get("endpoint_url"));
    if (props.containsKey("timeout_ms")) builder.timeoutMs(Long.parseLong(props.get("timeout_ms")));
    if (props.containsKey("max_concurrency"))
      builder.maxConcurrency(Long.parseLong(props.get("max_concurrency")));
    if (props.containsKey("store_response"))
      builder.storeResponse(Boolean.parseBoolean(props.get("store_response")));
    if (props.containsKey("result_ttl_seconds"))
      builder.resultTtlSeconds(Long.parseLong(props.get("result_ttl_seconds")));

    try {
      ctx.task = ctx.client.tasks().update(ctx.taskId, builder.build());
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I delete the task")
  public void deleteTask() {
    try {
      ctx.client.tasks().delete(ctx.taskId);
      ctx.lastError = null;
      ctx.lastStatusCode = 204;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
      ctx.errorResponse.put("status", e.getStatusCode());
      ctx.errorResponse.put("title", e.getTitle());
      ctx.errorResponse.put("detail", e.getMessage());
    }
  }

  @When("I delete a task with ID {string}")
  public void deleteTaskWithId(String id) {
    try {
      ctx.client.tasks().delete(id);
      ctx.lastError = null;
      ctx.lastStatusCode = 204;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
      ctx.errorResponse.put("status", e.getStatusCode());
      ctx.errorResponse.put("title", e.getTitle());
      ctx.errorResponse.put("detail", e.getMessage());
      ctx.errorResponse.put("type", e.getType());
    }
  }

  @When("I delete the first created task")
  public void deleteFirstCreatedTask() {
    try {
      ctx.client.tasks().delete(ctx.firstCreatedTaskId);
      ctx.lastError = null;
      ctx.lastStatusCode = 204;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I list tasks with limit {int} and offset {int}")
  public void listTasksWithLimitAndOffset(int limit, int offset) {
    try {
      ctx.taskListResponse =
          ctx.client.tasks().list(ListParams.builder().limit(limit).offset(offset).build());
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I list tasks")
  public void listTasks() {
    try {
      ctx.taskListResponse = ctx.client.tasks().list();
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
      ctx.errorResponse.put("status", e.getStatusCode());
      ctx.errorResponse.put("title", e.getTitle());
      ctx.errorResponse.put("detail", e.getMessage());
    }
  }

  @When("I list tasks using the new client")
  public void listTasksUsingNewClient() {
    try {
      ctx.taskListResponse = ctx.newClient.tasks().list();
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
      ctx.errorResponse.put("status", e.getStatusCode());
      ctx.errorResponse.put("title", e.getTitle());
      ctx.errorResponse.put("detail", e.getMessage());
    }
  }

  @When("I delete all tasks with name prefix {string}")
  public void deleteAllTasksWithPrefix(String prefix) {
    try {
      ListResponse<Task> allTasks =
          ctx.client.tasks().list(ListParams.builder().limit(200).build());
      for (Task t : allTasks.items()) {
        if (t.name().startsWith(prefix)) {
          try {
            ctx.client.tasks().delete(t.id());
          } catch (ApiException ignored) {
            // Best effort cleanup
          }
        }
      }
    } catch (ApiException ignored) {
      // Best effort cleanup
    }
  }

  @When("I submit a run for the task with payload:")
  public void submitRunWithPayload(DataTable dataTable) {
    Map<String, String> payload = dataTable.asMap();
    try {
      ctx.run =
          ctx.client
              .tasks()
              .submitRun(ctx.taskId, SubmitRunParams.builder().payload(payload).build());
      ctx.runId = ctx.run.id();
      ctx.lastError = null;
      ctx.lastStatusCode = 202;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I submit a run for the task with:")
  public void submitRunWithFields(DataTable dataTable) {
    Map<String, String> props = dataTable.asMap();
    SubmitRunParams.Builder builder = SubmitRunParams.builder();

    if (props.containsKey("payload")) {
      try {
        Object payload = JsonMapper.instance().readValue(props.get("payload"), Object.class);
        builder.payload(payload);
      } catch (Exception e) {
        builder.payload(props.get("payload"));
      }
    }
    if (props.containsKey("webhook_url")) {
      builder.webhookUrl(props.get("webhook_url"));
    }

    try {
      ctx.run = ctx.client.tasks().submitRun(ctx.taskId, builder.build());
      ctx.runId = ctx.run.id();
      ctx.lastError = null;
      ctx.lastStatusCode = 202;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I submit a run for the task")
  public void submitRunForTask() {
    try {
      ctx.run = ctx.client.tasks().submitRun(ctx.taskId, SubmitRunParams.builder().build());
      ctx.runId = ctx.run.id();
      ctx.lastError = null;
      ctx.lastStatusCode = 202;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I delete the parent task")
  public void deleteParentTask() {
    try {
      ctx.client.tasks().delete(ctx.parentTaskId);
      ctx.lastError = null;
      ctx.lastStatusCode = 204;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I delete the newly created task")
  public void deleteNewlyCreatedTask() {
    try {
      ctx.client
          .tasks()
          .delete(ctx.newlyCreatedTaskId.isEmpty() ? ctx.taskId : ctx.newlyCreatedTaskId);
      ctx.lastError = null;
      ctx.lastStatusCode = 204;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  // --- Then steps ---

  @Then("the task should have a {string} prefixed ID")
  public void taskShouldHavePrefixedId(String prefix) {
    assertThat(ctx.task).isNotNull();
    assertThat(ctx.task.id()).startsWith(prefix);
  }

  @Then("the task name should be {string}")
  public void taskNameShouldBe(String expected) {
    assertThat(ctx.task).isNotNull();
    assertThat(ctx.task.name()).isEqualTo(expected);
  }

  @Then("the task endpoint_url should be {string}")
  public void taskEndpointUrlShouldBe(String expected) {
    assertThat(ctx.task).isNotNull();
    assertThat(ctx.task.endpointUrl()).isEqualTo(expected);
  }

  @Then("the task timeout_ms should be {long}")
  public void taskTimeoutMsShouldBe(long expected) {
    assertThat(ctx.task).isNotNull();
    assertThat(ctx.task.timeoutMs()).isEqualTo(expected);
  }

  @Then("the task should have audit timestamps")
  public void taskShouldHaveAuditTimestamps() {
    assertThat(ctx.task).isNotNull();
    assertThat(ctx.task.audit()).isNotNull();
    assertThat(ctx.task.audit().createdAt()).isNotNull();
    assertThat(ctx.task.audit().createdBy()).isNotNull();
  }

  @Then("the task max_concurrency should be {long}")
  public void taskMaxConcurrencyShouldBe(long expected) {
    assertThat(ctx.task).isNotNull();
    assertThat(ctx.task.maxConcurrency()).isEqualTo(expected);
  }

  @Then("the task store_response should be true")
  public void taskStoreResponseShouldBeTrue() {
    assertThat(ctx.task).isNotNull();
    assertThat(ctx.task.storeResponse()).isTrue();
  }

  @Then("the task result_ttl_seconds should be {long}")
  public void taskResultTtlSecondsShouldBe(long expected) {
    assertThat(ctx.task).isNotNull();
    assertThat(ctx.task.resultTtlSeconds()).isEqualTo(expected);
  }

  @Then("the task success_codes should contain {long}")
  public void taskSuccessCodesShouldContain(long code) {
    assertThat(ctx.task).isNotNull();
    assertThat(ctx.task.successCodes()).contains(code);
  }

  @Then("the task permanent_failure_codes should contain {long}")
  public void taskPermanentFailureCodesShouldContain(long code) {
    assertThat(ctx.task).isNotNull();
    assertThat(ctx.task.permanentFailureCodes()).contains(code);
  }

  @Then("the task retry_policy max_attempts should be {long}")
  public void taskRetryPolicyMaxAttemptsShouldBe(long expected) {
    assertThat(ctx.task).isNotNull();
    assertThat(ctx.task.retryPolicy()).isNotNull();
    assertThat(ctx.task.retryPolicy().maxAttempts()).isEqualTo(expected);
  }

  @Then("the task retry_policy initial_delay_ms should be {long}")
  public void taskRetryPolicyInitialDelayMsShouldBe(long expected) {
    assertThat(ctx.task).isNotNull();
    assertThat(ctx.task.retryPolicy()).isNotNull();
    assertThat(ctx.task.retryPolicy().initialDelayMs()).isEqualTo(expected);
  }

  @Then("the task retry_policy multiplier should be {double}")
  public void taskRetryPolicyMultiplierShouldBe(double expected) {
    assertThat(ctx.task).isNotNull();
    assertThat(ctx.task.retryPolicy()).isNotNull();
    assertThat(ctx.task.retryPolicy().multiplier()).isEqualTo(expected);
  }

  @Then("the task retry_policy max_delay_ms should be {long}")
  public void taskRetryPolicyMaxDelayMsShouldBe(long expected) {
    assertThat(ctx.task).isNotNull();
    assertThat(ctx.task.retryPolicy()).isNotNull();
    assertThat(ctx.task.retryPolicy().maxDelayMs()).isEqualTo(expected);
  }

  @Then("the task rate_limit max_per_second should be {long}")
  public void taskRateLimitMaxPerSecondShouldBe(long expected) {
    assertThat(ctx.task).isNotNull();
    assertThat(ctx.task.rateLimit()).isNotNull();
    assertThat(ctx.task.rateLimit().maxPerSecond()).isEqualTo(expected);
  }

  @Then("the task list should have an {string} array")
  public void taskListShouldHaveArray(String field) {
    assertThat(ctx.taskListResponse).isNotNull();
    if ("items".equals(field)) {
      assertThat(ctx.taskListResponse.items()).isNotNull();
    }
  }

  @Then("the task list should have a {string} count of at least {int}")
  public void taskListShouldHaveCountOfAtLeast(String field, int minimum) {
    assertThat(ctx.taskListResponse).isNotNull();
    if ("total".equals(field)) {
      assertThat(ctx.taskListResponse.total()).isGreaterThanOrEqualTo(minimum);
    }
  }

  @Then("the task list {string} should be {int}")
  public void taskListFieldShouldBe(String field, int expected) {
    assertThat(ctx.taskListResponse).isNotNull();
    switch (field) {
      case "limit" -> assertThat(ctx.taskListResponse.limit()).isEqualTo(expected);
      case "offset" -> assertThat(ctx.taskListResponse.offset()).isEqualTo(expected);
      default -> throw new IllegalArgumentException("Unknown field: " + field);
    }
  }

  @Then("the task list {string} should contain at most {int} tasks")
  public void taskListShouldContainAtMost(String field, int max) {
    assertThat(ctx.taskListResponse).isNotNull();
    assertThat(ctx.taskListResponse.items()).hasSizeLessThanOrEqualTo(max);
  }

  @Then("the task list {string} should contain at least {int} task")
  public void taskListShouldContainAtLeast(String field, int min) {
    assertThat(ctx.taskListResponse).isNotNull();
    assertThat(ctx.taskListResponse.items()).hasSizeGreaterThanOrEqualTo(min);
  }

  @Then("the task list should have a {string} count")
  public void taskListShouldHaveCount(String field) {
    assertThat(ctx.taskListResponse).isNotNull();
    if ("total".equals(field)) {
      assertThat(ctx.taskListResponse.total()).isNotNull();
    }
  }

  @Then("the task list should have an {string} value")
  public void taskListShouldHaveAnValue(String field) {
    assertThat(ctx.taskListResponse).isNotNull();
    switch (field) {
      case "offset" -> assertThat(ctx.taskListResponse.offset()).isGreaterThanOrEqualTo(0);
      case "limit" -> assertThat(ctx.taskListResponse.limit()).isGreaterThan(0);
      default -> throw new IllegalArgumentException("Unknown field: " + field);
    }
  }

  @Then("the task list should have a {string} value")
  public void taskListShouldHaveAValue(String field) {
    taskListShouldHaveAnValue(field);
  }
}
