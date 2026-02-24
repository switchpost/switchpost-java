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

/** Parameters for creating a trigger. */
public final class CreateTriggerParams {

  private final String name;
  private final String type;
  private final String schedule;
  private final String timezone;
  private final String sourceTaskId;
  private final String onStatus;
  private final Boolean enabled;
  private final Boolean forwardResult;
  private final Object defaultPayload;

  private CreateTriggerParams(Builder builder) {
    if (builder.name == null || builder.name.isBlank()) {
      throw new IllegalArgumentException("name is required");
    }
    if (builder.type == null || builder.type.isBlank()) {
      throw new IllegalArgumentException("type is required");
    }
    this.name = builder.name;
    this.type = builder.type;
    this.schedule = builder.schedule;
    this.timezone = builder.timezone;
    this.sourceTaskId = builder.sourceTaskId;
    this.onStatus = builder.onStatus;
    this.enabled = builder.enabled;
    this.forwardResult = builder.forwardResult;
    this.defaultPayload = builder.defaultPayload;
  }

  public String name() {
    return name;
  }

  public String type() {
    return type;
  }

  public String schedule() {
    return schedule;
  }

  public String timezone() {
    return timezone;
  }

  public String sourceTaskId() {
    return sourceTaskId;
  }

  public String onStatus() {
    return onStatus;
  }

  public Boolean enabled() {
    return enabled;
  }

  public Boolean forwardResult() {
    return forwardResult;
  }

  public Object defaultPayload() {
    return defaultPayload;
  }

  /** Create a new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builder for {@link CreateTriggerParams}. */
  public static final class Builder {

    private String name;
    private String type;
    private String schedule;
    private String timezone;
    private String sourceTaskId;
    private String onStatus;
    private Boolean enabled;
    private Boolean forwardResult;
    private Object defaultPayload;

    private Builder() {}

    public Builder name(String name) {
      this.name = name;
      return this;
    }

    public Builder type(String type) {
      this.type = type;
      return this;
    }

    public Builder schedule(String schedule) {
      this.schedule = schedule;
      return this;
    }

    public Builder timezone(String timezone) {
      this.timezone = timezone;
      return this;
    }

    public Builder sourceTaskId(String sourceTaskId) {
      this.sourceTaskId = sourceTaskId;
      return this;
    }

    public Builder onStatus(String onStatus) {
      this.onStatus = onStatus;
      return this;
    }

    public Builder enabled(boolean enabled) {
      this.enabled = enabled;
      return this;
    }

    public Builder forwardResult(boolean forwardResult) {
      this.forwardResult = forwardResult;
      return this;
    }

    public Builder defaultPayload(Object defaultPayload) {
      this.defaultPayload = defaultPayload;
      return this;
    }

    public CreateTriggerParams build() {
      return new CreateTriggerParams(this);
    }
  }
}
