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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import run.switchpost.models.*;

@WireMockTest
class PrincipalsResourceTest {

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
  void listPrincipals() {
    stubFor(
        get(urlPathEqualTo("/principals")).willReturn(okJson(TestFixtures.principalListJson())));

    ListResponse<Principal> response = client.principals().list();

    assertThat(response.items()).hasSize(1);
    assertThat(response.items().get(0).name()).isEqualTo("Production Backend");
    assertThat(response.total()).isEqualTo(1);
  }

  @Test
  void getPrincipal() {
    stubFor(
        get(urlPathEqualTo("/principals/" + TestFixtures.PRINCIPAL_ID))
            .willReturn(okJson(TestFixtures.principalJson())));

    Principal principal = client.principals().get(TestFixtures.PRINCIPAL_ID);

    assertThat(principal.id()).isEqualTo(TestFixtures.PRINCIPAL_ID);
    assertThat(principal.type()).isEqualTo("api_key");
    assertThat(principal.name()).isEqualTo("Production Backend");
    assertThat(principal.keyPrefix()).isEqualTo("sp_");
    assertThat(principal.audit().createdBy()).isEqualTo("prn_abc123");
  }

  @Test
  void createPrincipal() {
    stubFor(
        post(urlPathEqualTo("/principals"))
            .willReturn(
                aResponse()
                    .withStatus(201)
                    .withHeader("Content-Type", "application/json")
                    .withBody(TestFixtures.createPrincipalResponseJson())));

    CreatePrincipalResponse response =
        client
            .principals()
            .create(
                CreatePrincipalParams.builder().type("api_key").name("Production Backend").build());

    assertThat(response.principal().name()).isEqualTo("Production Backend");
    assertThat(response.apiKey()).isEqualTo("sp_test_abcdef1234567890xyzw");

    verify(
        postRequestedFor(urlPathEqualTo("/principals"))
            .withRequestBody(matchingJsonPath("$.type", equalTo("api_key")))
            .withRequestBody(matchingJsonPath("$.name", equalTo("Production Backend")))
            .withHeader("Authorization", equalTo("ApiKey " + TestFixtures.TEST_API_KEY))
            .withHeader("SwitchPost-Version", equalTo("0.0.0")));
  }

  @Test
  void deletePrincipal() {
    stubFor(
        delete(urlPathEqualTo("/principals/" + TestFixtures.PRINCIPAL_ID))
            .willReturn(aResponse().withStatus(204)));

    client.principals().delete(TestFixtures.PRINCIPAL_ID);

    verify(deleteRequestedFor(urlPathEqualTo("/principals/" + TestFixtures.PRINCIPAL_ID)));
  }
}
