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
import java.time.Instant;
import java.util.Map;
import run.switchpost.SwitchPostClient;
import run.switchpost.errors.ApiException;
import run.switchpost.models.*;

/** Step definitions for Principal management feature. */
public class PrincipalSteps {

  private final ScenarioContext ctx;

  public PrincipalSteps(ScenarioContext ctx) {
    this.ctx = ctx;
  }

  // --- When steps ---

  @When("I create a principal with the following properties:")
  public void createPrincipalWithProperties(DataTable dataTable) {
    Map<String, String> props = dataTable.asMap();
    String type = props.get("type");
    String name = props.get("name");

    // If a required field is missing, bypass the builder and send a raw request
    if (type == null || name == null) {
      createPrincipalRaw(props);
      return;
    }

    try {
      CreatePrincipalParams.Builder builder = CreatePrincipalParams.builder().type(type).name(name);
      if (props.containsKey("email")) builder.email(props.get("email"));
      if (props.containsKey("oauth_provider")) builder.oauthProvider(props.get("oauth_provider"));
      if (props.containsKey("oauth_subject")) builder.oauthSubject(props.get("oauth_subject"));
      if (props.containsKey("expires_at"))
        builder.expiresAt(Instant.parse(props.get("expires_at")));

      ctx.createPrincipalResponse = ctx.client.principals().create(builder.build());
      ctx.principal = ctx.createPrincipalResponse.principal();
      ctx.principalId = ctx.principal.id();
      ctx.returnedApiKey =
          ctx.createPrincipalResponse.apiKey() != null ? ctx.createPrincipalResponse.apiKey() : "";
      ctx.createdPrincipalIds.add(ctx.principal.id());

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

  private void createPrincipalRaw(Map<String, String> props) {
    try {
      var body = new java.util.LinkedHashMap<String, Object>();
      if (props.containsKey("type")) body.put("type", props.get("type"));
      if (props.containsKey("name")) body.put("name", props.get("name"));
      if (props.containsKey("email")) body.put("email", props.get("email"));
      String json = run.switchpost.internal.JsonMapper.instance().writeValueAsString(body);
      RawRequest.send(ctx, "POST", "/principals", json);
    } catch (Exception e) {
      ctx.lastError = e;
      ctx.lastStatusCode = 500;
    }
  }

  @When("I get the principal by its ID")
  public void getPrincipalById() {
    try {
      ctx.principal = ctx.client.principals().get(ctx.principalId);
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

  @When("I get a principal with ID {string}")
  public void getPrincipalWithId(String id) {
    try {
      ctx.principal = ctx.client.principals().get(id);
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

  @When("I delete the principal")
  public void deletePrincipal() {
    try {
      ctx.client.principals().delete(ctx.principalId);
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

  @When("I delete a principal with ID {string}")
  public void deletePrincipalWithId(String id) {
    try {
      ctx.client.principals().delete(id);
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

  @When("I delete the principal using the original client")
  public void deletePrincipalUsingOriginalClient() {
    try {
      ctx.client.principals().delete(ctx.principalId);
      ctx.lastError = null;
      ctx.lastStatusCode = 204;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I list principals with limit {int} and offset {int}")
  public void listPrincipalsWithLimitAndOffset(int limit, int offset) {
    try {
      ctx.principalListResponse =
          ctx.client.principals().list(ListParams.builder().limit(limit).offset(offset).build());
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I list principals")
  public void listPrincipals() {
    try {
      ctx.principalListResponse = ctx.client.principals().list();
      ctx.lastError = null;
      ctx.lastStatusCode = 200;
      ctx.errorResponse.clear();
    } catch (ApiException e) {
      ctx.lastError = e;
      ctx.lastStatusCode = e.getStatusCode();
    }
  }

  @When("I delete all principals with name prefix {string}")
  public void deleteAllPrincipalsWithPrefix(String prefix) {
    try {
      ListResponse<Principal> allPrincipals =
          ctx.client.principals().list(ListParams.builder().limit(200).build());
      for (Principal p : allPrincipals.items()) {
        if (p.name().startsWith(prefix)) {
          try {
            ctx.client.principals().delete(p.id());
          } catch (ApiException ignored) {
            // Best effort cleanup
          }
        }
      }
    } catch (ApiException ignored) {
      // Best effort cleanup
    }
  }

  @When("I create a new client using the returned API key")
  public void createNewClientUsingReturnedApiKey() {
    String baseUrl = System.getenv("SWITCHPOST_API_URL");
    if (baseUrl == null) baseUrl = "http://localhost:8080";
    ctx.newClient = SwitchPostClient.builder().apiKey(ctx.returnedApiKey).baseUrl(baseUrl).build();
  }

  // --- Then steps ---

  @Then("the response should include a {string} object")
  public void responseShouldIncludeObject(String field) {
    if ("principal".equals(field)) {
      assertThat(ctx.createPrincipalResponse).isNotNull();
      assertThat(ctx.createPrincipalResponse.principal()).isNotNull();
    }
  }

  @Then("the principal should have a {string} prefixed ID")
  public void principalShouldHavePrefixedId(String prefix) {
    assertThat(ctx.principal).isNotNull();
    assertThat(ctx.principal.id()).startsWith(prefix);
  }

  @Then("the principal name should be {string}")
  public void principalNameShouldBe(String expected) {
    assertThat(ctx.principal).isNotNull();
    assertThat(ctx.principal.name()).isEqualTo(expected);
  }

  @Then("the principal type should be {string}")
  public void principalTypeShouldBe(String expected) {
    assertThat(ctx.principal).isNotNull();
    assertThat(ctx.principal.type()).isEqualTo(expected);
  }

  @Then("the principal should have audit timestamps")
  public void principalShouldHaveAuditTimestamps() {
    assertThat(ctx.principal).isNotNull();
    assertThat(ctx.principal.audit()).isNotNull();
    assertThat(ctx.principal.audit().createdAt()).isNotNull();
    assertThat(ctx.principal.audit().createdBy()).isNotNull();
  }

  @Then("the response should include an {string} string")
  public void responseShouldIncludeString(String field) {
    if ("api_key".equals(field)) {
      assertThat(ctx.createPrincipalResponse).isNotNull();
      assertThat(ctx.createPrincipalResponse.apiKey()).isNotNull();
      assertThat(ctx.createPrincipalResponse.apiKey()).isNotEmpty();
    }
  }

  @Then("the principal should have a key_prefix")
  public void principalShouldHaveKeyPrefix() {
    assertThat(ctx.principal).isNotNull();
    assertThat(ctx.principal.keyPrefix()).isNotNull();
    assertThat(ctx.principal.keyPrefix()).isNotEmpty();
  }

  @Then("the principal expires_at should be present")
  public void principalExpiresAtShouldBePresent() {
    assertThat(ctx.principal).isNotNull();
    assertThat(ctx.principal.expiresAt()).isNotNull();
  }

  @Then("the principal email should be {string}")
  public void principalEmailShouldBe(String expected) {
    assertThat(ctx.principal).isNotNull();
    assertThat(ctx.principal.email()).isEqualTo(expected);
  }

  @Then("the principal list should have an {string} array")
  public void principalListShouldHaveArray(String field) {
    assertThat(ctx.principalListResponse).isNotNull();
    if ("items".equals(field)) {
      assertThat(ctx.principalListResponse.items()).isNotNull();
    }
  }

  @Then("the principal list should have a {string} count of at least {int}")
  public void principalListShouldHaveCountOfAtLeast(String field, int minimum) {
    assertThat(ctx.principalListResponse).isNotNull();
    if ("total".equals(field)) {
      assertThat(ctx.principalListResponse.total()).isGreaterThanOrEqualTo(minimum);
    }
  }

  @Then("the principal list {string} should be {int}")
  public void principalListFieldShouldBe(String field, int expected) {
    assertThat(ctx.principalListResponse).isNotNull();
    switch (field) {
      case "limit" -> assertThat(ctx.principalListResponse.limit()).isEqualTo(expected);
      case "offset" -> assertThat(ctx.principalListResponse.offset()).isEqualTo(expected);
      default -> throw new IllegalArgumentException("Unknown field: " + field);
    }
  }

  @Then("the principal list {string} should contain at most {int} principals")
  public void principalListShouldContainAtMost(String field, int max) {
    assertThat(ctx.principalListResponse).isNotNull();
    assertThat(ctx.principalListResponse.items()).hasSizeLessThanOrEqualTo(max);
  }

  @Then("the principal list {string} should contain at least {int} principal")
  public void principalListShouldContainAtLeast(String field, int min) {
    assertThat(ctx.principalListResponse).isNotNull();
    assertThat(ctx.principalListResponse.items()).hasSizeGreaterThanOrEqualTo(min);
  }

  @Then("the principal list should have a {string} count")
  public void principalListShouldHaveCount(String field) {
    assertThat(ctx.principalListResponse).isNotNull();
    if ("total".equals(field)) {
      assertThat(ctx.principalListResponse.total()).isNotNull();
    }
  }

  @Then("the principal list should have an {string} value")
  public void principalListShouldHaveAnValue(String field) {
    assertThat(ctx.principalListResponse).isNotNull();
    switch (field) {
      case "offset" -> assertThat(ctx.principalListResponse.offset()).isGreaterThanOrEqualTo(0);
      case "limit" -> assertThat(ctx.principalListResponse.limit()).isGreaterThan(0);
      default -> throw new IllegalArgumentException("Unknown field: " + field);
    }
  }

  @Then("the principal list should have a {string} value")
  public void principalListShouldHaveAValue(String field) {
    principalListShouldHaveAnValue(field);
  }
}
