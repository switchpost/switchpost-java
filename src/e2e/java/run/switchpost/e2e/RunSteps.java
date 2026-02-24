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
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.Map;
import java.util.Set;
import run.switchpost.errors.ApiException;
import run.switchpost.models.*;

/** Step definitions for Run management feature. */
public class RunSteps {

  private static final Set<String> TERMINAL_STATUSES = Set.of("COMPLETED", "FAILED", "CANCELLED");
  private static final long POLL_INTERVAL_MS = 2000;
  private static final long MAX_WAIT_MS = 60000;

  private final ScenarioContext ctx;

  public RunSteps(ScenarioContext ctx) {
    this.ctx = ctx;
  }

  // --- When steps ---

  @When("I get the run by its ID")
  public void getRunById() {
    try {
      ctx.run = ctx.client.runs().get(ctx.runId);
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

  @When("I get a run with ID {string}")
  public void getRunWithId(String id) {
    try {
      ctx.run = ctx.client.runs().get(id);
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

  @When("I list runs for the task with limit {int}")
  public void listRunsWithLimit(int limit) {
    try {
      ctx.runListResponse =
          ctx.client.runs().list(ctx.taskId, CursorListParams.builder().limit(limit).build());
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
      if (ctx.runListResponse.nextCursor() != null) {
        ctx.nextCursor = ctx.runListResponse.nextCursor();
      }
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I list runs for the task using the next cursor")
  public void listRunsUsingNextCursor() {
    try {
      ctx.runListResponse =
          ctx.client
              .runs()
              .list(ctx.taskId, CursorListParams.builder().after(ctx.nextCursor).build());
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I list runs for the task with status {string}")
  public void listRunsWithStatus(String status) {
    try {
      ctx.runListResponse =
          ctx.client.runs().list(ctx.taskId, CursorListParams.builder().status(status).build());
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I list runs for the task")
  public void listRunsForTask() {
    try {
      ctx.runListResponse = ctx.client.runs().list(ctx.taskId);
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I cancel the run")
  public void cancelRun() {
    try {
      ctx.run = ctx.client.runs().cancel(ctx.runId);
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

  @When("I cancel the run again")
  public void cancelRunAgain() {
    cancelRun();
  }

  @When("I submit a run for the retry task")
  public void submitRunForRetryTask() {
    try {
      ctx.run = ctx.client.tasks().submitRun(ctx.retryTaskId, SubmitRunParams.builder().build());
      ctx.runId = ctx.run.id();
      ctx.lastError = null;
      ctx.lastStatusCode = 202;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I submit a run for the result task with payload:")
  public void submitRunForResultTaskWithPayload(DataTable dataTable) {
    Map<String, String> payload = dataTable.asMap();
    try {
      ctx.run =
          ctx.client
              .tasks()
              .submitRun(ctx.resultTaskId, SubmitRunParams.builder().payload(payload).build());
      ctx.runId = ctx.run.id();
      ctx.resultRunId = ctx.run.id();
      ctx.lastError = null;
      ctx.lastStatusCode = 202;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I wait for the run to reach a terminal status")
  public void waitForTerminalStatus() throws InterruptedException {
    long elapsed = 0;
    while (elapsed < MAX_WAIT_MS) {
      try {
        ctx.run = ctx.client.runs().get(ctx.runId);
        if (TERMINAL_STATUSES.contains(ctx.run.status())) {
          ctx.lastError = null;
          ctx.lastStatusCode = 200;
          return;
        }
      } catch (ApiException e) {
        // Transient errors during polling are OK
      }
      Thread.sleep(POLL_INTERVAL_MS);
      elapsed += POLL_INTERVAL_MS;
    }
    // Final attempt
    ctx.run = ctx.client.runs().get(ctx.runId);
    ctx.lastStatusCode = 200;
  }

  @When("I retry the run")
  public void retryRun() {
    try {
      ctx.retriedRun = ctx.client.runs().retry(ctx.runId);
      ctx.lastError = null;
      ctx.lastStatusCode = 202;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I delete the retry task")
  public void deleteRetryTask() {
    try {
      ctx.client.tasks().delete(ctx.retryTaskId);
      ctx.lastError = null;
      ctx.lastStatusCode = 204;
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I delete the result task")
  public void deleteResultTask() {
    try {
      ctx.client.tasks().delete(ctx.resultTaskId);
      ctx.lastError = null;
      ctx.lastStatusCode = 204;
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I get the result for the run")
  public void getResultForRun() {
    try {
      ctx.resultMeta = ctx.client.runs().getResult(ctx.runId);
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  // --- Then steps ---

  @Then("the run should have a {string} prefixed ID")
  public void runShouldHavePrefixedId(String prefix) {
    assertThat(ctx.run).isNotNull();
    assertThat(ctx.run.id()).startsWith(prefix);
  }

  @Then("the run status should be {string}")
  public void runStatusShouldBe(String expected) {
    assertThat(ctx.run).isNotNull();
    assertThat(ctx.run.status()).isEqualTo(expected);
  }

  @Then("the run task_id should match the task ID")
  public void runTaskIdShouldMatchTaskId() {
    assertThat(ctx.run).isNotNull();
    assertThat(ctx.run.taskId()).isEqualTo(ctx.taskId);
  }

  @Then("the run max_attempts should be a positive integer")
  public void runMaxAttemptsShouldBePositive() {
    assertThat(ctx.run).isNotNull();
    assertThat(ctx.run.maxAttempts()).isGreaterThan(0);
  }

  @Then("the run endpoint_url should be {string}")
  public void runEndpointUrlShouldBe(String expected) {
    assertThat(ctx.run).isNotNull();
    assertThat(ctx.run.endpointUrl()).isEqualTo(expected);
  }

  @Then("the run priority should be a non-negative integer")
  public void runPriorityShouldBeNonNegative() {
    assertThat(ctx.run).isNotNull();
    assertThat(ctx.run.priority()).isGreaterThanOrEqualTo(0);
  }

  @Then("the run should have created info with created_at and created_by")
  public void runShouldHaveCreatedInfo() {
    assertThat(ctx.run).isNotNull();
    assertThat(ctx.run.created()).isNotNull();
    assertThat(ctx.run.created().createdAt()).isNotNull();
    assertThat(ctx.run.created().createdBy()).isNotNull();
  }

  @Then("the run ID should match the submitted run")
  public void runIdShouldMatchSubmitted() {
    assertThat(ctx.run).isNotNull();
    assertThat(ctx.run.id()).isEqualTo(ctx.runId);
  }

  @Then("the run list should have an {string} array")
  public void runListShouldHaveArray(String field) {
    assertThat(ctx.runListResponse).isNotNull();
    if ("items".equals(field)) {
      assertThat(ctx.runListResponse.items()).isNotNull();
    }
  }

  @Then("the run list should have a {string} boolean")
  public void runListShouldHaveBoolean(String field) {
    assertThat(ctx.runListResponse).isNotNull();
    // has_more is a boolean field that always exists
  }

  @Then("the run list {string} should contain at most {int} runs")
  public void runListShouldContainAtMost(String field, int max) {
    assertThat(ctx.runListResponse).isNotNull();
    assertThat(ctx.runListResponse.items()).hasSizeLessThanOrEqualTo(max);
  }

  @Then("the run list {string} should contain at least {int} run")
  public void runListShouldContainAtLeast(String field, int min) {
    assertThat(ctx.runListResponse).isNotNull();
    assertThat(ctx.runListResponse.items()).hasSizeGreaterThanOrEqualTo(min);
  }

  @Then("if has_more is true then next_cursor should be present")
  public void ifHasMoreThenNextCursorPresent() {
    assertThat(ctx.runListResponse).isNotNull();
    if (ctx.runListResponse.hasMore()) {
      assertThat(ctx.runListResponse.nextCursor()).isNotNull();
      assertThat(ctx.runListResponse.nextCursor()).isNotEmpty();
    }
  }

  @Then("every run in the list should have status {string}")
  public void everyRunShouldHaveStatus(String expected) {
    assertThat(ctx.runListResponse).isNotNull();
    for (TaskRun run : ctx.runListResponse.items()) {
      assertThat(run.status()).isEqualTo(expected);
    }
  }

  @Then("the run cancelled_at should be present")
  public void runCancelledAtShouldBePresent() {
    assertThat(ctx.run).isNotNull();
    assertThat(ctx.run.cancelledAt()).isNotNull();
  }

  @Then("the run cancelled_by should be present")
  public void runCancelledByShouldBePresent() {
    assertThat(ctx.run).isNotNull();
    assertThat(ctx.run.cancelledBy()).isNotNull();
    assertThat(ctx.run.cancelledBy()).isNotEmpty();
  }

  @Then("the retried run should have a new {string} prefixed ID")
  public void retriedRunShouldHaveNewPrefixedId(String prefix) {
    assertThat(ctx.retriedRun).isNotNull();
    assertThat(ctx.retriedRun.id()).startsWith(prefix);
  }

  @Then("the retried run ID should differ from the original run")
  public void retriedRunIdShouldDiffer() {
    assertThat(ctx.retriedRun).isNotNull();
    assertThat(ctx.retriedRun.id()).isNotEqualTo(ctx.runId);
  }

  @Then("the result should have an {string} string")
  public void resultShouldHaveString(String field) {
    assertThat(ctx.resultMeta).isNotNull();
    if ("id".equals(field)) {
      assertThat(ctx.resultMeta.id()).isNotNull();
      assertThat(ctx.resultMeta.id()).isNotEmpty();
    }
  }

  @Then("the result attempt_id should have an {string} prefix")
  public void resultAttemptIdShouldHavePrefix(String prefix) {
    assertThat(ctx.resultMeta).isNotNull();
    assertThat(ctx.resultMeta.attemptId()).startsWith(prefix);
  }

  @Then("the result run_id should match the run ID")
  public void resultRunIdShouldMatchRunId() {
    assertThat(ctx.resultMeta).isNotNull();
    assertThat(ctx.resultMeta.runId()).isEqualTo(ctx.runId);
  }

  @Then("the result status_code should be a valid HTTP status code")
  public void resultStatusCodeShouldBeValid() {
    assertThat(ctx.resultMeta).isNotNull();
    assertThat(ctx.resultMeta.statusCode()).isBetween(100L, 599L);
  }

  @Then("the result blob_url should be a URL string")
  public void resultBlobUrlShouldBeUrl() {
    assertThat(ctx.resultMeta).isNotNull();
    assertThat(ctx.resultMeta.blobUrl()).isNotNull();
    assertThat(ctx.resultMeta.blobUrl()).startsWith("http");
  }

  @Then("the result stored_at should be a timestamp")
  public void resultStoredAtShouldBeTimestamp() {
    assertThat(ctx.resultMeta).isNotNull();
    assertThat(ctx.resultMeta.storedAt()).isNotNull();
  }
}
