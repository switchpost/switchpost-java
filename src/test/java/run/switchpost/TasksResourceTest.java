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

import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import run.switchpost.models.*;

@WireMockTest
class TasksResourceTest {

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
  void listTasks() {
    stubFor(get(urlPathEqualTo("/tasks")).willReturn(okJson(TestFixtures.taskListJson())));

    ListResponse<Task> response = client.tasks().list();

    assertThat(response.items()).hasSize(1);
    assertThat(response.items().get(0).name()).isEqualTo("send-email");
    assertThat(response.total()).isEqualTo(1);
  }

  @Test
  void listTasksWithParams() {
    stubFor(
        get(urlPathEqualTo("/tasks"))
            .withQueryParam("limit", equalTo("10"))
            .withQueryParam("offset", equalTo("0"))
            .willReturn(okJson(TestFixtures.taskListJson())));

    ListResponse<Task> response =
        client.tasks().list(ListParams.builder().limit(10).offset(0).build());

    assertThat(response.items()).hasSize(1);
  }

  @Test
  void getTask() {
    stubFor(
        get(urlPathEqualTo("/tasks/" + TestFixtures.TASK_ID))
            .willReturn(okJson(TestFixtures.taskJson())));

    Task task = client.tasks().get(TestFixtures.TASK_ID);

    assertThat(task.id()).isEqualTo(TestFixtures.TASK_ID);
    assertThat(task.name()).isEqualTo("send-email");
    assertThat(task.endpointUrl()).isEqualTo("https://example.com/api/send");
    assertThat(task.timeoutMs()).isEqualTo(30000);
    assertThat(task.retryPolicy().maxAttempts()).isEqualTo(3);
    assertThat(task.successCodes()).containsExactly(200L, 201L);
    assertThat(task.permanentFailureCodes()).containsExactly(400L, 422L);
    assertThat(task.storeResponse()).isTrue();
    assertThat(task.audit().createdBy()).isEqualTo("prn_abc123");
  }

  @Test
  void createTask() {
    stubFor(
        post(urlPathEqualTo("/tasks"))
            .willReturn(
                aResponse()
                    .withStatus(201)
                    .withHeader("Content-Type", "application/json")
                    .withBody(TestFixtures.taskJson())));

    Task task =
        client
            .tasks()
            .create(
                CreateTaskParams.builder()
                    .name("send-email")
                    .endpointUrl("https://example.com/api/send")
                    .timeoutMs(30000)
                    .build());

    assertThat(task.name()).isEqualTo("send-email");

    verify(
        postRequestedFor(urlPathEqualTo("/tasks"))
            .withRequestBody(matchingJsonPath("$.name", equalTo("send-email")))
            .withRequestBody(
                matchingJsonPath("$.endpoint_url", equalTo("https://example.com/api/send")))
            .withHeader("Authorization", equalTo("ApiKey " + TestFixtures.TEST_API_KEY))
            .withHeader("SwitchPost-Version", equalTo("0.0.0"))
            .withHeader("Content-Type", equalTo("application/json")));
  }

  @Test
  void updateTask() {
    stubFor(
        patch(urlPathEqualTo("/tasks/" + TestFixtures.TASK_ID))
            .willReturn(okJson(TestFixtures.taskJson())));

    Task task =
        client
            .tasks()
            .update(
                TestFixtures.TASK_ID,
                UpdateTaskParams.builder().endpointUrl("https://example.com/api/v2/send").build());

    assertThat(task).isNotNull();

    verify(
        patchRequestedFor(urlPathEqualTo("/tasks/" + TestFixtures.TASK_ID))
            .withRequestBody(
                matchingJsonPath("$.endpoint_url", equalTo("https://example.com/api/v2/send"))));
  }

  @Test
  void deleteTask() {
    stubFor(
        delete(urlPathEqualTo("/tasks/" + TestFixtures.TASK_ID))
            .willReturn(aResponse().withStatus(204)));

    client.tasks().delete(TestFixtures.TASK_ID);

    verify(deleteRequestedFor(urlPathEqualTo("/tasks/" + TestFixtures.TASK_ID)));
  }

  @Test
  void submitRun() {
    stubFor(
        post(urlPathEqualTo("/tasks/" + TestFixtures.TASK_ID + "/runs"))
            .willReturn(
                aResponse()
                    .withStatus(202)
                    .withHeader("Content-Type", "application/json")
                    .withBody(TestFixtures.taskRunJson())));

    TaskRun run =
        client
            .tasks()
            .submitRun(
                TestFixtures.TASK_ID,
                SubmitRunParams.builder().payload(java.util.Map.of("key", "value")).build());

    assertThat(run.id()).isEqualTo(TestFixtures.RUN_ID);
    assertThat(run.status()).isEqualTo("COMPLETED");
  }

  @Test
  void listAutoPagingMultiplePages() {
    // Page 1: 2 items at offset 0
    stubFor(
        get(urlPathEqualTo("/tasks"))
            .withQueryParam("offset", equalTo("0"))
            .withQueryParam("limit", equalTo("2"))
            .willReturn(
                okJson(
                    TestFixtures.taskListJson(
                        TestFixtures.taskJson() + "," + TestFixtures.taskJson2(), 0, 2, 3))));

    // Page 2: 1 item at offset 2
    stubFor(
        get(urlPathEqualTo("/tasks"))
            .withQueryParam("offset", equalTo("2"))
            .withQueryParam("limit", equalTo("2"))
            .willReturn(okJson(TestFixtures.taskListJson(TestFixtures.taskJson2(), 2, 2, 3))));

    var tasks = new ArrayList<Task>();
    client
        .tasks()
        .listAutoPaging(ListParams.builder().limit(2).offset(0).build())
        .forEach(tasks::add);

    assertThat(tasks).hasSize(3);
  }

  @Test
  void listAutoPagingEmptyResult() {
    stubFor(get(urlPathEqualTo("/tasks")).willReturn(okJson(TestFixtures.emptyListJson())));

    var tasks = new ArrayList<Task>();
    client.tasks().listAutoPaging().forEach(tasks::add);

    assertThat(tasks).isEmpty();
  }
}
