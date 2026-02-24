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

import java.time.Duration;

/**
 * Immutable configuration for the SwitchPost API client.
 *
 * <p>SwitchPost is self-hosted, so there is no default base URL. Authentication is via API key
 * ({@code Authorization: ApiKey}) or bearer token ({@code Authorization: Bearer}).
 */
public record SwitchPostClientConfig(
    String apiKey, String accessToken, String baseUrl, Duration timeout, String version) {

  /** Default request timeout. */
  public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);

  /** Default API version. */
  public static final String DEFAULT_VERSION = "0.0.0";
}
