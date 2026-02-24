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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class SwitchPostClientTest {

  @Test
  void buildWithApiKey() {
    SwitchPostClient client =
        SwitchPostClient.builder()
            .baseUrl(TestFixtures.TEST_BASE_URL)
            .apiKey(TestFixtures.TEST_API_KEY)
            .build();

    assertThat(client).isNotNull();
    assertThat(client.config().apiKey()).isEqualTo(TestFixtures.TEST_API_KEY);
    assertThat(client.config().accessToken()).isNull();
  }

  @Test
  void buildWithAccessToken() {
    SwitchPostClient client =
        SwitchPostClient.builder()
            .baseUrl(TestFixtures.TEST_BASE_URL)
            .accessToken("eyJhbGciOiJSUzI1NiJ9.test")
            .build();

    assertThat(client).isNotNull();
    assertThat(client.config().accessToken()).isEqualTo("eyJhbGciOiJSUzI1NiJ9.test");
    assertThat(client.config().apiKey()).isNull();
  }

  @Test
  void buildWithAllOptions() {
    SwitchPostClient client =
        SwitchPostClient.builder()
            .apiKey(TestFixtures.TEST_API_KEY)
            .baseUrl("https://custom.api.dev")
            .timeout(Duration.ofSeconds(60))
            .version("2026-02-16")
            .build();

    assertThat(client.config().baseUrl()).isEqualTo("https://custom.api.dev");
    assertThat(client.config().timeout()).isEqualTo(Duration.ofSeconds(60));
    assertThat(client.config().version()).isEqualTo("2026-02-16");
  }

  @Test
  void buildWithoutBaseUrlThrows() {
    assertThatThrownBy(() -> SwitchPostClient.builder().apiKey(TestFixtures.TEST_API_KEY).build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Base URL is required");
  }

  @Test
  void buildWithoutAuthThrows() {
    assertThatThrownBy(() -> SwitchPostClient.builder().baseUrl(TestFixtures.TEST_BASE_URL).build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("SWITCHPOST_API_KEY");
  }

  @Test
  void buildWithBlankApiKeyAndNoTokenThrows() {
    assertThatThrownBy(
            () ->
                SwitchPostClient.builder()
                    .baseUrl(TestFixtures.TEST_BASE_URL)
                    .apiKey("   ")
                    .build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("SWITCHPOST_API_KEY");
  }

  @Test
  void baseUrlTrailingSlashStripped() {
    SwitchPostClient client =
        SwitchPostClient.builder()
            .apiKey(TestFixtures.TEST_API_KEY)
            .baseUrl("https://api.example.com/")
            .build();

    assertThat(client.config().baseUrl()).isEqualTo("https://api.example.com");
  }

  @Test
  void defaultConfig() {
    SwitchPostClient client =
        SwitchPostClient.builder()
            .apiKey(TestFixtures.TEST_API_KEY)
            .baseUrl(TestFixtures.TEST_BASE_URL)
            .build();

    assertThat(client.config().timeout()).isEqualTo(SwitchPostClientConfig.DEFAULT_TIMEOUT);
    assertThat(client.config().version()).isEqualTo(SwitchPostClientConfig.DEFAULT_VERSION);
  }

  @Test
  void resourcesNotNull() {
    SwitchPostClient client =
        SwitchPostClient.builder()
            .apiKey(TestFixtures.TEST_API_KEY)
            .baseUrl(TestFixtures.TEST_BASE_URL)
            .build();

    assertThat(client.tasks()).isNotNull();
    assertThat(client.triggers()).isNotNull();
    assertThat(client.runs()).isNotNull();
    assertThat(client.attempts()).isNotNull();
    assertThat(client.webhooks()).isNotNull();
    assertThat(client.principals()).isNotNull();
    assertThat(client.bindings()).isNotNull();
    assertThat(client.settings()).isNotNull();
    assertThat(client.admin()).isNotNull();
  }
}
