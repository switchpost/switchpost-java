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

package run.switchpost;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import run.switchpost.errors.*;
import run.switchpost.models.CreateTaskParams;

@WireMockTest
class ErrorHandlingTest {

  private SwitchPostClient client;

  @BeforeEach
  void setUp(WireMockRuntimeInfo wmRuntimeInfo) {
    client =
        SwitchPostClient.builder()
            .apiKey(TestFixtures.TEST_API_KEY)
            .baseUrl(wmRuntimeInfo.getHttpBaseUrl())
            .build();
  }

  @Test
  void badRequest400() {
    stubFor(
        get(urlPathEqualTo("/tasks/" + TestFixtures.TASK_ID))
            .willReturn(
                aResponse()
                    .withStatus(400)
                    .withHeader("Content-Type", "application/json")
                    .withBody(TestFixtures.errorJson("Bad Request", "Invalid parameters", 400))));

    assertThatThrownBy(() -> client.tasks().get(TestFixtures.TASK_ID))
        .isInstanceOf(BadRequestException.class)
        .satisfies(
            e -> {
              BadRequestException ex = (BadRequestException) e;
              assertThat(ex.getStatusCode()).isEqualTo(400);
              assertThat(ex.getTitle()).isEqualTo("Bad Request");
              assertThat(ex.getMessage()).isEqualTo("Invalid parameters");
            });
  }

  @Test
  void authentication401() {
    stubFor(
        get(urlPathEqualTo("/tasks/" + TestFixtures.TASK_ID))
            .willReturn(
                aResponse()
                    .withStatus(401)
                    .withHeader("Content-Type", "application/json")
                    .withBody(TestFixtures.errorJson("Unauthorized", "Invalid API key", 401))));

    assertThatThrownBy(() -> client.tasks().get(TestFixtures.TASK_ID))
        .isInstanceOf(AuthenticationException.class)
        .satisfies(
            e -> {
              AuthenticationException ex = (AuthenticationException) e;
              assertThat(ex.getStatusCode()).isEqualTo(401);
              assertThat(ex.getTitle()).isEqualTo("Unauthorized");
            });
  }

  @Test
  void permissionDenied403() {
    stubFor(
        get(urlPathEqualTo("/tasks/" + TestFixtures.TASK_ID))
            .willReturn(
                aResponse()
                    .withStatus(403)
                    .withHeader("Content-Type", "application/json")
                    .withBody(
                        TestFixtures.errorJson("Forbidden", "Insufficient permissions", 403))));

    assertThatThrownBy(() -> client.tasks().get(TestFixtures.TASK_ID))
        .isInstanceOf(PermissionDeniedException.class)
        .satisfies(
            e -> {
              PermissionDeniedException ex = (PermissionDeniedException) e;
              assertThat(ex.getStatusCode()).isEqualTo(403);
            });
  }

  @Test
  void notFound404() {
    stubFor(
        get(urlPathEqualTo("/tasks/" + TestFixtures.TASK_ID))
            .willReturn(
                aResponse()
                    .withStatus(404)
                    .withHeader("Content-Type", "application/json")
                    .withBody(TestFixtures.errorJson("Not Found", "Task not found", 404))));

    assertThatThrownBy(() -> client.tasks().get(TestFixtures.TASK_ID))
        .isInstanceOf(NotFoundException.class)
        .satisfies(
            e -> {
              NotFoundException ex = (NotFoundException) e;
              assertThat(ex.getStatusCode()).isEqualTo(404);
              assertThat(ex.getTitle()).isEqualTo("Not Found");
              assertThat(ex.getMessage()).isEqualTo("Task not found");
            });
  }

  @Test
  void conflict409() {
    stubFor(
        get(urlPathEqualTo("/tasks/" + TestFixtures.TASK_ID))
            .willReturn(
                aResponse()
                    .withStatus(409)
                    .withHeader("Content-Type", "application/json")
                    .withBody(TestFixtures.errorJson("Conflict", "Task already exists", 409))));

    assertThatThrownBy(() -> client.tasks().get(TestFixtures.TASK_ID))
        .isInstanceOf(ConflictException.class)
        .satisfies(
            e -> {
              ConflictException ex = (ConflictException) e;
              assertThat(ex.getStatusCode()).isEqualTo(409);
            });
  }

  @Test
  void unprocessableEntity422() {
    stubFor(
        get(urlPathEqualTo("/tasks/" + TestFixtures.TASK_ID))
            .willReturn(
                aResponse()
                    .withStatus(422)
                    .withHeader("Content-Type", "application/json")
                    .withBody(
                        TestFixtures.errorJson("Unprocessable Entity", "Validation failed", 422))));

    assertThatThrownBy(() -> client.tasks().get(TestFixtures.TASK_ID))
        .isInstanceOf(UnprocessableEntityException.class)
        .satisfies(
            e -> {
              UnprocessableEntityException ex = (UnprocessableEntityException) e;
              assertThat(ex.getStatusCode()).isEqualTo(422);
            });
  }

  @Test
  void rateLimited429() {
    stubFor(
        get(urlPathEqualTo("/tasks/" + TestFixtures.TASK_ID))
            .willReturn(
                aResponse()
                    .withStatus(429)
                    .withHeader("Content-Type", "application/json")
                    .withBody(
                        TestFixtures.errorJson("Too Many Requests", "Rate limit exceeded", 429))));

    assertThatThrownBy(() -> client.tasks().get(TestFixtures.TASK_ID))
        .isInstanceOf(RateLimitException.class)
        .satisfies(
            e -> {
              RateLimitException ex = (RateLimitException) e;
              assertThat(ex.getStatusCode()).isEqualTo(429);
            });
  }

  @Test
  void internalServer500() {
    stubFor(
        get(urlPathEqualTo("/tasks/" + TestFixtures.TASK_ID))
            .willReturn(
                aResponse()
                    .withStatus(500)
                    .withHeader("Content-Type", "application/json")
                    .withBody(
                        TestFixtures.errorJson(
                            "Internal Server Error", "Internal server error", 500))));

    assertThatThrownBy(() -> client.tasks().get(TestFixtures.TASK_ID))
        .isInstanceOf(InternalServerException.class)
        .satisfies(
            e -> {
              InternalServerException ex = (InternalServerException) e;
              assertThat(ex.getStatusCode()).isEqualTo(500);
              assertThat(ex.getTitle()).isEqualTo("Internal Server Error");
            });
  }

  @Test
  void errorWithDetails() {
    stubFor(
        post(urlPathEqualTo("/tasks"))
            .willReturn(
                aResponse()
                    .withStatus(400)
                    .withHeader("Content-Type", "application/json")
                    .withBody(TestFixtures.errorWithDetailsJson())));

    assertThatThrownBy(
            () ->
                client
                    .tasks()
                    .create(
                        CreateTaskParams.builder()
                            .name("x")
                            .endpointUrl("https://example.com")
                            .build()))
        .isInstanceOf(BadRequestException.class)
        .satisfies(
            e -> {
              BadRequestException ex = (BadRequestException) e;
              assertThat(ex.getErrors()).hasSize(1);
              assertThat(ex.getErrors().get(0).location()).isEqualTo("body.name");
              assertThat(ex.getErrors().get(0).message())
                  .isEqualTo("Name must be at least 1 character");
              assertThat(ex.getInstance()).isEqualTo("/tasks");
            });
  }

  @Test
  void malformedJsonError() {
    stubFor(
        get(urlPathEqualTo("/tasks/" + TestFixtures.TASK_ID))
            .willReturn(
                aResponse()
                    .withStatus(502)
                    .withHeader("Content-Type", "text/html")
                    .withBody("<html>Bad Gateway</html>")));

    assertThatThrownBy(() -> client.tasks().get(TestFixtures.TASK_ID))
        .isInstanceOf(InternalServerException.class)
        .satisfies(
            e -> {
              ApiException ex = (ApiException) e;
              assertThat(ex.getStatusCode()).isEqualTo(502);
              assertThat(ex.getMessage()).isEqualTo("HTTP 502");
              assertThat(ex.getTitle()).isEqualTo("Unknown Error");
            });
  }

  @Test
  void networkError() {
    // Client pointing to a port where nothing is listening
    SwitchPostClient badClient =
        SwitchPostClient.builder()
            .apiKey(TestFixtures.TEST_API_KEY)
            .baseUrl("http://localhost:1")
            .build();

    assertThatThrownBy(() -> badClient.tasks().get(TestFixtures.TASK_ID))
        .isInstanceOf(SwitchPostException.class)
        .hasMessageContaining("Request failed");
  }
}
