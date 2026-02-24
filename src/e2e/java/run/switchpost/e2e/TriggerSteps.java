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
import run.switchpost.errors.ApiException;
import run.switchpost.internal.JsonMapper;
import run.switchpost.models.*;

/** Step definitions for Trigger management feature. */
public class TriggerSteps {

  private final ScenarioContext ctx;

  public TriggerSteps(ScenarioContext ctx) {
    this.ctx = ctx;
  }

  // --- When steps ---

  @When("I create a trigger on the task with the following properties:")
  public void createTriggerOnTask(DataTable dataTable) {
    Map<String, String> props = dataTable.asMap();
    createTriggerOnTaskId(ctx.taskId, props);
  }

  @When("I create a trigger on the first task with the following properties:")
  public void createTriggerOnFirstTask(DataTable dataTable) {
    Map<String, String> props = dataTable.asMap();
    // The "first task" is the parent task from the Background
    createTriggerOnTaskId(ctx.parentTaskId, props);
  }

  private void createTriggerOnTaskId(String taskId, Map<String, String> props) {
    String name = props.get("name");
    String type = props.get("type");

    // If a required field is missing, bypass the builder and send a raw request
    if (name == null || type == null) {
      createTriggerRaw(taskId, props);
      return;
    }

    try {
      CreateTriggerParams.Builder builder = CreateTriggerParams.builder().name(name).type(type);
      if (props.containsKey("schedule")) builder.schedule(props.get("schedule"));
      if (props.containsKey("timezone")) builder.timezone(props.get("timezone"));
      if (props.containsKey("enabled")) builder.enabled(Boolean.parseBoolean(props.get("enabled")));
      if (props.containsKey("forward_result"))
        builder.forwardResult(Boolean.parseBoolean(props.get("forward_result")));
      if (props.containsKey("on_status")) builder.onStatus(props.get("on_status"));
      if (props.containsKey("default_payload")) {
        try {
          Object payload =
              JsonMapper.instance().readValue(props.get("default_payload"), Object.class);
          builder.defaultPayload(payload);
        } catch (Exception e) {
          builder.defaultPayload(props.get("default_payload"));
        }
      }
      if (props.containsKey("source_task_id")) {
        String sourceId = props.get("source_task_id");
        if ("<source_task_id>".equals(sourceId)) {
          sourceId = ctx.sourceTaskId;
        }
        builder.sourceTaskId(sourceId);
      }

      ctx.trigger = ctx.client.triggers().create(taskId, builder.build());
      ctx.triggerId = ctx.trigger.id();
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
    }
  }

  private void createTriggerRaw(String taskId, Map<String, String> props) {
    try {
      var body = new java.util.LinkedHashMap<String, Object>();
      if (props.containsKey("name")) body.put("name", props.get("name"));
      if (props.containsKey("type")) body.put("type", props.get("type"));
      if (props.containsKey("schedule")) body.put("schedule", props.get("schedule"));
      String json = JsonMapper.instance().writeValueAsString(body);
      RawRequest.send(ctx, "POST", "/tasks/" + taskId + "/triggers", json);
    } catch (Exception e) {
      ctx.lastError = e;
      ctx.lastStatusCode = 500;
    }
  }

  @When("I get the trigger by its ID")
  public void getTriggerById() {
    try {
      ctx.trigger = ctx.client.triggers().get(ctx.trigger.taskId(), ctx.triggerId);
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

  @When("I get trigger {string} on task {string}")
  public void getTriggerOnTask(String triggerId, String taskId) {
    try {
      ctx.trigger = ctx.client.triggers().get(taskId, triggerId);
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

  @When("I update the trigger with the following properties:")
  public void updateTrigger(DataTable dataTable) {
    Map<String, String> props = dataTable.asMap();
    UpdateTriggerParams.Builder builder = UpdateTriggerParams.builder();
    if (props.containsKey("name")) builder.name(props.get("name"));
    if (props.containsKey("schedule")) builder.schedule(props.get("schedule"));
    if (props.containsKey("timezone")) builder.timezone(props.get("timezone"));
    if (props.containsKey("enabled")) builder.enabled(Boolean.parseBoolean(props.get("enabled")));
    if (props.containsKey("on_status")) builder.onStatus(props.get("on_status"));
    if (props.containsKey("forward_result"))
      builder.forwardResult(Boolean.parseBoolean(props.get("forward_result")));

    try {
      ctx.trigger =
          ctx.client.triggers().update(ctx.trigger.taskId(), ctx.triggerId, builder.build());
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I delete the trigger")
  public void deleteTrigger() {
    try {
      ctx.client.triggers().delete(ctx.trigger.taskId(), ctx.triggerId);
      ctx.lastError = null;
      ctx.lastStatusCode = 204;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I delete the source task")
  public void deleteSourceTask() {
    try {
      ctx.client.tasks().delete(ctx.sourceTaskId);
      ctx.lastError = null;
      ctx.lastStatusCode = 204;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I list triggers for the task")
  public void listTriggersForTask() {
    try {
      ctx.triggerListResponse = ctx.client.triggers().list(ctx.taskId);
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I list triggers for the newly created task")
  public void listTriggersForNewlyCreatedTask() {
    try {
      ctx.triggerListResponse = ctx.client.triggers().list(ctx.taskId);
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I delete all triggers with name prefix {string}")
  public void deleteAllTriggersWithPrefix(String prefix) {
    try {
      ItemsResponse<Trigger> triggers = ctx.client.triggers().list(ctx.taskId);
      for (Trigger t : triggers.items()) {
        if (t.name().startsWith(prefix)) {
          try {
            ctx.client.triggers().delete(ctx.taskId, t.id());
          } catch (ApiException ignored) {
            // Best effort cleanup
          }
        }
      }
    } catch (ApiException ignored) {
      // Best effort cleanup
    }
  }

  // --- Then steps ---

  @Then("the trigger should have a {string} prefixed ID")
  public void triggerShouldHavePrefixedId(String prefix) {
    assertThat(ctx.trigger).isNotNull();
    assertThat(ctx.trigger.id()).startsWith(prefix);
  }

  @Then("the trigger name should be {string}")
  public void triggerNameShouldBe(String expected) {
    assertThat(ctx.trigger).isNotNull();
    assertThat(ctx.trigger.name()).isEqualTo(expected);
  }

  @Then("the trigger type should be {string}")
  public void triggerTypeShouldBe(String expected) {
    assertThat(ctx.trigger).isNotNull();
    assertThat(ctx.trigger.type()).isEqualTo(expected);
  }

  @Then("the trigger schedule should be {string}")
  public void triggerScheduleShouldBe(String expected) {
    assertThat(ctx.trigger).isNotNull();
    assertThat(ctx.trigger.schedule()).isEqualTo(expected);
  }

  @Then("the trigger timezone should be {string}")
  public void triggerTimezoneShouldBe(String expected) {
    assertThat(ctx.trigger).isNotNull();
    assertThat(ctx.trigger.timezone()).isEqualTo(expected);
  }

  @Then("the trigger enabled should be true")
  public void triggerEnabledShouldBeTrue() {
    assertThat(ctx.trigger).isNotNull();
    assertThat(ctx.trigger.enabled()).isTrue();
  }

  @Then("the trigger enabled should be false")
  public void triggerEnabledShouldBeFalse() {
    assertThat(ctx.trigger).isNotNull();
    assertThat(ctx.trigger.enabled()).isFalse();
  }

  @Then("the trigger task_id should match the parent task ID")
  public void triggerTaskIdShouldMatchParent() {
    assertThat(ctx.trigger).isNotNull();
    assertThat(ctx.trigger.taskId()).isEqualTo(ctx.parentTaskId);
  }

  @Then("the trigger should have audit timestamps")
  public void triggerShouldHaveAuditTimestamps() {
    assertThat(ctx.trigger).isNotNull();
    assertThat(ctx.trigger.audit()).isNotNull();
    assertThat(ctx.trigger.audit().createdAt()).isNotNull();
    assertThat(ctx.trigger.audit().createdBy()).isNotNull();
  }

  @Then("the trigger source_task_id should match the source task ID")
  public void triggerSourceTaskIdShouldMatchSource() {
    assertThat(ctx.trigger).isNotNull();
    assertThat(ctx.trigger.sourceTaskId()).isEqualTo(ctx.sourceTaskId);
  }

  @Then("the trigger on_status should be {string}")
  public void triggerOnStatusShouldBe(String expected) {
    assertThat(ctx.trigger).isNotNull();
    assertThat(ctx.trigger.onStatus()).isEqualTo(expected);
  }

  @Then("the trigger forward_result should be true")
  public void triggerForwardResultShouldBeTrue() {
    assertThat(ctx.trigger).isNotNull();
    assertThat(ctx.trigger.forwardResult()).isTrue();
  }

  @Then("the trigger default_payload should contain {string}")
  public void triggerDefaultPayloadShouldContain(String key) {
    assertThat(ctx.trigger).isNotNull();
    assertThat(ctx.trigger.defaultPayload()).isNotNull();
    assertThat(ctx.trigger.defaultPayload().toString()).contains(key);
  }

  @Then("the trigger list should have an {string} array")
  public void triggerListShouldHaveArray(String field) {
    assertThat(ctx.triggerListResponse).isNotNull();
    if ("items".equals(field)) {
      assertThat(ctx.triggerListResponse.items()).isNotNull();
    }
  }

  @Then("the trigger list {string} should contain at least {int} triggers")
  public void triggerListShouldContainAtLeast(String field, int min) {
    assertThat(ctx.triggerListResponse).isNotNull();
    assertThat(ctx.triggerListResponse.items()).hasSizeGreaterThanOrEqualTo(min);
  }

  @Then("the trigger list {string} should be empty")
  public void triggerListShouldBeEmpty(String field) {
    assertThat(ctx.triggerListResponse).isNotNull();
    assertThat(ctx.triggerListResponse.items()).isEmpty();
  }
}
