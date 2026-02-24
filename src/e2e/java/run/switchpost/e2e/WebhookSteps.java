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

/** Step definitions for Webhook management feature. */
public class WebhookSteps {

  private final ScenarioContext ctx;

  public WebhookSteps(ScenarioContext ctx) {
    this.ctx = ctx;
  }

  // --- When steps ---

  @When("I create a webhook on the run with the following properties:")
  public void createWebhookOnRun(DataTable dataTable) {
    Map<String, String> props = dataTable.asMap();
    String url = props.get("url");

    // If the required url field is missing, bypass the builder and send a raw request
    if (url == null) {
      createWebhookRaw(props);
      return;
    }

    try {
      CreateWebhookParams.Builder builder = CreateWebhookParams.builder().url(url);
      if (props.containsKey("secret")) builder.secret(props.get("secret"));

      ctx.webhook = ctx.client.webhooks().create(ctx.runId, builder.build());
      ctx.webhookId = ctx.webhook.id();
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

  private void createWebhookRaw(Map<String, String> props) {
    try {
      var body = new java.util.LinkedHashMap<String, Object>();
      if (props.containsKey("url")) body.put("url", props.get("url"));
      if (props.containsKey("secret")) body.put("secret", props.get("secret"));
      String json = run.switchpost.internal.JsonMapper.instance().writeValueAsString(body);
      RawRequest.send(ctx, "POST", "/runs/" + ctx.runId + "/webhooks", json);
    } catch (Exception e) {
      ctx.lastError = e;
      ctx.lastStatusCode = 500;
    }
  }

  @When("I list webhooks for the run")
  public void listWebhooksForRun() {
    try {
      ctx.webhookListResponse = ctx.client.webhooks().list(ctx.runId);
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I list webhooks for the new run")
  public void listWebhooksForNewRun() {
    try {
      ctx.webhookListResponse = ctx.client.webhooks().list(ctx.newRunId);
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I delete the webhook")
  public void deleteWebhook() {
    try {
      ctx.client.webhooks().delete(ctx.runId, ctx.webhookId);
      ctx.deletedWebhookId = ctx.webhookId;
      ctx.lastError = null;
      ctx.lastStatusCode = 204;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I delete a webhook with ID {string} on the run")
  public void deleteWebhookWithId(String webhookId) {
    try {
      ctx.client.webhooks().delete(ctx.runId, webhookId);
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

  @When("I delete all webhooks for the run")
  public void deleteAllWebhooksForRun() {
    try {
      ItemsResponse<Webhook> webhooks = ctx.client.webhooks().list(ctx.runId);
      for (Webhook w : webhooks.items()) {
        try {
          ctx.client.webhooks().delete(ctx.runId, w.id());
        } catch (ApiException ignored) {
          // Best effort cleanup
        }
      }
    } catch (ApiException ignored) {
      // Best effort cleanup
    }
  }

  // --- Then steps ---

  @Then("the webhook should have a {string} prefixed ID")
  public void webhookShouldHavePrefixedId(String prefix) {
    assertThat(ctx.webhook).isNotNull();
    assertThat(ctx.webhook.id()).startsWith(prefix);
  }

  @Then("the webhook url should be {string}")
  public void webhookUrlShouldBe(String expected) {
    assertThat(ctx.webhook).isNotNull();
    assertThat(ctx.webhook.url()).isEqualTo(expected);
  }

  @Then("the webhook run_id should match the run ID")
  public void webhookRunIdShouldMatchRunId() {
    assertThat(ctx.webhook).isNotNull();
    assertThat(ctx.webhook.runId()).isEqualTo(ctx.runId);
  }

  @Then("the webhook should have created info with created_at and created_by")
  public void webhookShouldHaveCreatedInfo() {
    assertThat(ctx.webhook).isNotNull();
    assertThat(ctx.webhook.created()).isNotNull();
    assertThat(ctx.webhook.created().createdAt()).isNotNull();
    assertThat(ctx.webhook.created().createdBy()).isNotNull();
  }

  @Then("the webhook list should have an {string} array")
  public void webhookListShouldHaveArray(String field) {
    assertThat(ctx.webhookListResponse).isNotNull();
    if ("items".equals(field)) {
      assertThat(ctx.webhookListResponse.items()).isNotNull();
    }
  }

  @Then("the webhook list {string} should contain at least {int} webhook")
  public void webhookListShouldContainAtLeast(String field, int min) {
    assertThat(ctx.webhookListResponse).isNotNull();
    assertThat(ctx.webhookListResponse.items()).hasSizeGreaterThanOrEqualTo(min);
  }

  @Then("the webhook list {string} should contain at least {int} webhooks")
  public void webhookListShouldContainAtLeastPlural(String field, int min) {
    webhookListShouldContainAtLeast(field, min);
  }

  @Then("the webhook list should contain the created webhook")
  public void webhookListShouldContainCreated() {
    assertThat(ctx.webhookListResponse).isNotNull();
    boolean found =
        ctx.webhookListResponse.items().stream().anyMatch(w -> w.id().equals(ctx.webhookId));
    assertThat(found).isTrue();
  }

  @Then("the webhook list {string} should not contain the deleted webhook")
  public void webhookListShouldNotContainDeleted(String field) {
    assertThat(ctx.webhookListResponse).isNotNull();
    boolean found =
        ctx.webhookListResponse.items().stream().anyMatch(w -> w.id().equals(ctx.deletedWebhookId));
    assertThat(found).isFalse();
  }

  @Then("the webhook list {string} should be empty")
  public void webhookListShouldBeEmpty(String field) {
    assertThat(ctx.webhookListResponse).isNotNull();
    assertThat(ctx.webhookListResponse.items()).isEmpty();
  }
}
