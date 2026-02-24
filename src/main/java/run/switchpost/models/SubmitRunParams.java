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

package run.switchpost.models;

/** Parameters for submitting a task run. */
public final class SubmitRunParams {

  private final Object payload;
  private final String webhookUrl;

  private SubmitRunParams(Builder builder) {
    this.payload = builder.payload;
    this.webhookUrl = builder.webhookUrl;
  }

  /** JSON payload for the run. */
  public Object payload() {
    return payload;
  }

  /** Optional webhook URL to notify on completion. */
  public String webhookUrl() {
    return webhookUrl;
  }

  /** Create a new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builder for {@link SubmitRunParams}. */
  public static final class Builder {

    private Object payload;
    private String webhookUrl;

    private Builder() {}

    public Builder payload(Object payload) {
      this.payload = payload;
      return this;
    }

    public Builder webhookUrl(String webhookUrl) {
      this.webhookUrl = webhookUrl;
      return this;
    }

    public SubmitRunParams build() {
      return new SubmitRunParams(this);
    }
  }
}
