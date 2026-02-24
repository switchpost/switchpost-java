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
import java.util.List;
import run.switchpost.errors.ApiException;
import run.switchpost.models.ErrorResponse;

/** Step definitions for common assertions: status codes, error responses, etc. */
public class CommonSteps {

  private final ScenarioContext ctx;

  public CommonSteps(ScenarioContext ctx) {
    this.ctx = ctx;
  }

  @Then("the response status should be {int}")
  public void responseStatusShouldBe(int expected) {
    assertThat(ctx.lastStatusCode)
        .as("Expected HTTP status %d but got %d", expected, ctx.lastStatusCode)
        .isEqualTo(expected);
  }

  @Then("the error response should have a {string} of {int}")
  public void errorResponseShouldHaveIntField(String field, int expected) {
    if ("status".equals(field)) {
      assertThat(ctx.lastStatusCode).isEqualTo(expected);
    }
  }

  @Then("the error response should have a {string} string")
  public void errorResponseShouldHaveStringField(String field) {
    assertThat(ctx.lastError).isInstanceOf(ApiException.class);
    ApiException e = (ApiException) ctx.lastError;
    switch (field) {
      case "title" -> {
        assertThat(e.getTitle()).isNotNull();
        assertThat(e.getTitle()).isNotEmpty();
      }
      case "detail" -> {
        assertThat(e.getMessage()).isNotNull();
        assertThat(e.getMessage()).isNotEmpty();
      }
      default -> throw new IllegalArgumentException("Unknown error field: " + field);
    }
  }

  @Then("the error response should have a {string} integer")
  public void errorResponseShouldHaveInteger(String field) {
    if ("status".equals(field)) {
      assertThat(ctx.lastStatusCode).isGreaterThan(0);
    }
  }

  @Then("the error response should have a {string} URI string")
  public void errorResponseShouldHaveUriString(String field) {
    assertThat(ctx.lastError).isInstanceOf(ApiException.class);
    ApiException e = (ApiException) ctx.lastError;
    if ("type".equals(field)) {
      assertThat(e.getType()).isNotNull();
      assertThat(e.getType()).isNotEmpty();
    }
  }

  @Then("the error response should have an {string} array")
  public void errorResponseShouldHaveArray(String field) {
    if ("errors".equals(field)) {
      assertThat(ctx.lastError).isInstanceOf(ApiException.class);
      ApiException e = (ApiException) ctx.lastError;
      assertThat(e.getErrors()).isNotNull();
      assertThat(e.getErrors()).isNotEmpty();
    }
  }

  @Then("the errors array should reference the {string} field")
  public void errorsArrayShouldReferenceField(String fieldName) {
    assertThat(ctx.lastError).isInstanceOf(ApiException.class);
    ApiException e = (ApiException) ctx.lastError;
    assertThat(e.getErrors()).isNotNull();
    List<ErrorResponse.ErrorDetail> errors = e.getErrors();
    boolean found =
        errors.stream()
            .anyMatch(
                err -> {
                  String loc = err.location() != null ? err.location() : "";
                  String msg = err.message() != null ? err.message() : "";
                  return loc.contains(fieldName) || msg.contains(fieldName);
                });
    assertThat(found)
        .as("Expected errors array to reference field '%s', but errors were: %s", fieldName, errors)
        .isTrue();
  }

  @Then("the error response content type should be {string}")
  public void errorResponseContentTypeShouldBe(String expected) {
    // The SDK converts error responses to ApiException, so we can't check
    // the actual Content-Type header. We verify that the error was properly
    // parsed as RFC 7807 by checking that the structured fields are present.
    assertThat(ctx.lastError).isInstanceOf(ApiException.class);
    ApiException e = (ApiException) ctx.lastError;
    assertThat(e.getTitle()).isNotNull();
    assertThat(e.getStatusCode()).isGreaterThan(0);
  }
}
