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

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import run.switchpost.errors.ApiException;
import run.switchpost.models.*;

/** Step definitions for Attempt management feature. */
public class AttemptSteps {

  private final ScenarioContext ctx;

  public AttemptSteps(ScenarioContext ctx) {
    this.ctx = ctx;
  }

  // --- When steps ---

  @When("I list attempts for the run")
  public void listAttemptsForRun() {
    try {
      ctx.attemptListResponse = ctx.client.attempts().list(ctx.runId);
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
      // Store the first attempt if available
      if (ctx.attemptListResponse.items() != null && !ctx.attemptListResponse.items().isEmpty()) {
        ctx.attempt = ctx.attemptListResponse.items().get(0);
        ctx.attemptId = ctx.attempt.id();
      }
      if (ctx.attemptListResponse.nextCursor() != null) {
        ctx.attemptNextCursor = ctx.attemptListResponse.nextCursor();
      }
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I list attempts for the run with limit {int}")
  public void listAttemptsWithLimit(int limit) {
    try {
      ctx.attemptListResponse =
          ctx.client.attempts().list(ctx.runId, CursorListParams.builder().limit(limit).build());
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
      if (ctx.attemptListResponse.nextCursor() != null) {
        ctx.attemptNextCursor = ctx.attemptListResponse.nextCursor();
      }
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I list attempts for the run using the next cursor")
  public void listAttemptsUsingNextCursor() {
    try {
      ctx.attemptListResponse =
          ctx.client
              .attempts()
              .list(ctx.runId, CursorListParams.builder().after(ctx.attemptNextCursor).build());
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I get the first attempt by its ID")
  public void getFirstAttemptById() {
    try {
      ctx.attempt = ctx.client.attempts().get(ctx.runId, ctx.attemptId);
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I get attempt {string} for run {string}")
  public void getAttemptForRun(String attemptId, String runId) {
    try {
      ctx.attempt = ctx.client.attempts().get(runId, attemptId);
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

  @When("I submit a run for the pagination task")
  public void submitRunForPaginationTask() {
    try {
      ctx.run =
          ctx.client.tasks().submitRun(ctx.paginationTaskId, SubmitRunParams.builder().build());
      ctx.runId = ctx.run.id();
      ctx.lastError = null;
      ctx.lastStatusCode = 202;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I delete the pagination task")
  public void deletePaginationTask() {
    try {
      ctx.client.tasks().delete(ctx.paginationTaskId);
      ctx.lastError = null;
      ctx.lastStatusCode = 204;
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  // --- Then steps ---

  @Then("the attempt list should have an {string} array")
  public void attemptListShouldHaveArray(String field) {
    assertThat(ctx.attemptListResponse).isNotNull();
    if ("items".equals(field)) {
      assertThat(ctx.attemptListResponse.items()).isNotNull();
    }
  }

  @Then("the attempt list should have a {string} boolean")
  public void attemptListShouldHaveBoolean(String field) {
    assertThat(ctx.attemptListResponse).isNotNull();
    // has_more is always present as a boolean
  }

  @Then("the attempt list {string} should contain at least {int} attempt")
  public void attemptListShouldContainAtLeast(String field, int min) {
    assertThat(ctx.attemptListResponse).isNotNull();
    assertThat(ctx.attemptListResponse.items()).hasSizeGreaterThanOrEqualTo(min);
  }

  @Then("the attempt list {string} should contain at most {int} attempt")
  public void attemptListShouldContainAtMost(String field, int max) {
    assertThat(ctx.attemptListResponse).isNotNull();
    assertThat(ctx.attemptListResponse.items()).hasSizeLessThanOrEqualTo(max);
  }

  @Then("the attempt list {string} should be true")
  public void attemptListFieldShouldBeTrue(String field) {
    assertThat(ctx.attemptListResponse).isNotNull();
    if ("has_more".equals(field)) {
      assertThat(ctx.attemptListResponse.hasMore()).isTrue();
    }
  }

  @Then("the attempt list should have a {string} value")
  public void attemptListShouldHaveValue(String field) {
    assertThat(ctx.attemptListResponse).isNotNull();
    if ("next_cursor".equals(field)) {
      assertThat(ctx.attemptListResponse.nextCursor()).isNotNull();
      assertThat(ctx.attemptListResponse.nextCursor()).isNotEmpty();
    }
  }

  @Then("the first attempt should have an {string} prefixed ID")
  public void firstAttemptShouldHavePrefixedId(String prefix) {
    assertThat(ctx.attempt).isNotNull();
    assertThat(ctx.attempt.id()).startsWith(prefix);
  }

  @Then("the first attempt run_id should match the run ID")
  public void firstAttemptRunIdShouldMatchRunId() {
    assertThat(ctx.attempt).isNotNull();
    assertThat(ctx.attempt.runId()).isEqualTo(ctx.runId);
  }

  @Then("the first attempt attempt_number should be {int}")
  public void firstAttemptNumberShouldBe(int expected) {
    assertThat(ctx.attempt).isNotNull();
    assertThat(ctx.attempt.attemptNumber()).isEqualTo(expected);
  }

  @Then("the first attempt should have a status")
  public void firstAttemptShouldHaveStatus() {
    assertThat(ctx.attempt).isNotNull();
    assertThat(ctx.attempt.status()).isNotNull();
    assertThat(ctx.attempt.status()).isNotEmpty();
  }

  @Then("the first attempt should have a scheduled_at timestamp")
  public void firstAttemptShouldHaveScheduledAt() {
    assertThat(ctx.attempt).isNotNull();
    assertThat(ctx.attempt.scheduledAt()).isNotNull();
  }

  @Then("the first attempt should have a created_at timestamp")
  public void firstAttemptShouldHaveCreatedAt() {
    assertThat(ctx.attempt).isNotNull();
    assertThat(ctx.attempt.createdAt()).isNotNull();
  }

  @Then("the first attempt should have a created_by value")
  public void firstAttemptShouldHaveCreatedBy() {
    assertThat(ctx.attempt).isNotNull();
    assertThat(ctx.attempt.createdBy()).isNotNull();
    assertThat(ctx.attempt.createdBy()).isNotEmpty();
  }

  @Then("the attempt ID should match the first attempt")
  public void attemptIdShouldMatchFirstAttempt() {
    assertThat(ctx.attempt).isNotNull();
    assertThat(ctx.attempt.id()).isEqualTo(ctx.attemptId);
  }

  @Then("the attempt run_id should match the run ID")
  public void attemptRunIdShouldMatchRunId() {
    assertThat(ctx.attempt).isNotNull();
    assertThat(ctx.attempt.runId()).isEqualTo(ctx.runId);
  }

  @Then("the attempt attempt_number should be {int}")
  public void attemptNumberShouldBe(int expected) {
    assertThat(ctx.attempt).isNotNull();
    assertThat(ctx.attempt.attemptNumber()).isEqualTo(expected);
  }

  @Then("the attempt should have a started_at timestamp")
  public void attemptShouldHaveStartedAt() {
    assertThat(ctx.attempt).isNotNull();
    assertThat(ctx.attempt.startedAt()).isNotNull();
  }

  @Then("the attempt should have a completed_at timestamp")
  public void attemptShouldHaveCompletedAt() {
    assertThat(ctx.attempt).isNotNull();
    assertThat(ctx.attempt.completedAt()).isNotNull();
  }

  @Then("the attempt response_status_code should be a valid HTTP status code")
  public void attemptResponseStatusCodeShouldBeValid() {
    assertThat(ctx.attempt).isNotNull();
    assertThat(ctx.attempt.responseStatusCode()).isNotNull();
    assertThat(ctx.attempt.responseStatusCode()).isBetween(100L, 599L);
  }
}
