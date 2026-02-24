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
import run.switchpost.models.*;

/** Step definitions for Binding management feature. */
public class BindingSteps {

  private final ScenarioContext ctx;

  public BindingSteps(ScenarioContext ctx) {
    this.ctx = ctx;
  }

  // --- When steps ---

  @When("I create a binding for the principal with the following properties:")
  public void createBindingForPrincipal(DataTable dataTable) {
    Map<String, String> props = dataTable.asMap();
    String role = props.get("role");
    String resourceType = props.get("resource_type");
    String resourceId = props.get("resource_id");

    // If a required field is missing, bypass the builder and send a raw request
    if (role == null || resourceType == null || resourceId == null) {
      createBindingRaw(props);
      return;
    }

    if ("<task_id>".equals(resourceId)) {
      resourceId = ctx.taskId;
    }

    try {
      CreateBindingParams params =
          CreateBindingParams.builder()
              .role(role)
              .resourceType(resourceType)
              .resourceId(resourceId)
              .build();

      ctx.binding = ctx.client.bindings().createForPrincipal(ctx.principalId, params);
      ctx.bindingId = ctx.binding.id();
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

  private void createBindingRaw(Map<String, String> props) {
    try {
      var body = new java.util.LinkedHashMap<String, Object>();
      if (props.containsKey("role")) body.put("role", props.get("role"));
      if (props.containsKey("resource_type")) body.put("resource_type", props.get("resource_type"));
      if (props.containsKey("resource_id")) body.put("resource_id", props.get("resource_id"));
      String json = run.switchpost.internal.JsonMapper.instance().writeValueAsString(body);
      RawRequest.send(ctx, "POST", "/principals/" + ctx.principalId + "/bindings", json);
    } catch (Exception e) {
      ctx.lastError = e;
      ctx.lastStatusCode = 500;
    }
  }

  @When("I list bindings for the principal")
  public void listBindingsForPrincipal() {
    try {
      ctx.bindingListResponse = ctx.client.bindings().listForPrincipal(ctx.principalId);
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I list bindings for the new principal")
  public void listBindingsForNewPrincipal() {
    try {
      ctx.bindingListResponse = ctx.client.bindings().listForPrincipal(ctx.newPrincipalId);
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I delete the binding by its ID")
  public void deleteBindingById() {
    try {
      ctx.client.bindings().delete(ctx.bindingId);
      ctx.deletedBindingId = ctx.bindingId;
      ctx.lastError = null;
      ctx.lastStatusCode = 204;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I delete a binding with ID {string}")
  public void deleteBindingWithId(String id) {
    try {
      ctx.client.bindings().delete(id);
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

  @When("I delete all bindings for the principal")
  public void deleteAllBindingsForPrincipal() {
    try {
      ItemsResponse<PolicyBinding> bindings =
          ctx.client.bindings().listForPrincipal(ctx.principalId);
      for (PolicyBinding b : bindings.items()) {
        try {
          ctx.client.bindings().delete(b.id());
        } catch (ApiException ignored) {
          // Best effort cleanup
        }
      }
    } catch (ApiException ignored) {
      // Best effort cleanup
    }
  }

  @When("I delete the new principal")
  public void deleteNewPrincipal() {
    try {
      ctx.client.principals().delete(ctx.newPrincipalId);
      ctx.lastError = null;
      ctx.lastStatusCode = 204;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  // --- Then steps ---

  @Then("the binding should have a {string} prefixed ID")
  public void bindingShouldHavePrefixedId(String prefix) {
    assertThat(ctx.binding).isNotNull();
    assertThat(ctx.binding.id()).startsWith(prefix);
  }

  @Then("the binding role should be {string}")
  public void bindingRoleShouldBe(String expected) {
    assertThat(ctx.binding).isNotNull();
    assertThat(ctx.binding.role()).isEqualTo(expected);
  }

  @Then("the binding resource_type should be {string}")
  public void bindingResourceTypeShouldBe(String expected) {
    assertThat(ctx.binding).isNotNull();
    assertThat(ctx.binding.resourceType()).isEqualTo(expected);
  }

  @Then("the binding resource_id should be {string}")
  public void bindingResourceIdShouldBe(String expected) {
    assertThat(ctx.binding).isNotNull();
    assertThat(ctx.binding.resourceId()).isEqualTo(expected);
  }

  @Then("the binding resource_id should match the task ID")
  public void bindingResourceIdShouldMatchTaskId() {
    assertThat(ctx.binding).isNotNull();
    assertThat(ctx.binding.resourceId()).isEqualTo(ctx.taskId);
  }

  @Then("the binding principal_id should match the principal ID")
  public void bindingPrincipalIdShouldMatchPrincipalId() {
    assertThat(ctx.binding).isNotNull();
    assertThat(ctx.binding.principalId()).isEqualTo(ctx.principalId);
  }

  @Then("the binding should have created info with created_at and created_by")
  public void bindingShouldHaveCreatedInfo() {
    assertThat(ctx.binding).isNotNull();
    assertThat(ctx.binding.created()).isNotNull();
    assertThat(ctx.binding.created().createdAt()).isNotNull();
    assertThat(ctx.binding.created().createdBy()).isNotNull();
  }

  @Then("the binding list should have an {string} array")
  public void bindingListShouldHaveArray(String field) {
    assertThat(ctx.bindingListResponse).isNotNull();
    if ("items".equals(field)) {
      assertThat(ctx.bindingListResponse.items()).isNotNull();
    }
  }

  @Then("the binding list {string} should contain at least {int} binding")
  public void bindingListShouldContainAtLeast(String field, int min) {
    assertThat(ctx.bindingListResponse).isNotNull();
    assertThat(ctx.bindingListResponse.items()).hasSizeGreaterThanOrEqualTo(min);
  }

  @Then("the binding list {string} should contain at least {int} bindings")
  public void bindingListShouldContainAtLeastPlural(String field, int min) {
    bindingListShouldContainAtLeast(field, min);
  }

  @Then("the binding list should contain the created binding")
  public void bindingListShouldContainCreated() {
    assertThat(ctx.bindingListResponse).isNotNull();
    boolean found =
        ctx.bindingListResponse.items().stream().anyMatch(b -> b.id().equals(ctx.bindingId));
    assertThat(found).isTrue();
  }

  @Then("the binding list {string} should not contain the deleted binding")
  public void bindingListShouldNotContainDeleted(String field) {
    assertThat(ctx.bindingListResponse).isNotNull();
    boolean found =
        ctx.bindingListResponse.items().stream().anyMatch(b -> b.id().equals(ctx.deletedBindingId));
    assertThat(found).isFalse();
  }

  @Then("the binding list {string} should be empty")
  public void bindingListShouldBeEmpty(String field) {
    assertThat(ctx.bindingListResponse).isNotNull();
    assertThat(ctx.bindingListResponse.items()).isEmpty();
  }
}
