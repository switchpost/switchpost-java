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

/** Parameters for creating a policy binding. */
public final class CreateBindingParams {

  private final String role;
  private final String resourceType;
  private final String resourceId;

  private CreateBindingParams(Builder builder) {
    if (builder.role == null || builder.role.isBlank()) {
      throw new IllegalArgumentException("role is required");
    }
    if (builder.resourceType == null || builder.resourceType.isBlank()) {
      throw new IllegalArgumentException("resourceType is required");
    }
    if (builder.resourceId == null || builder.resourceId.isBlank()) {
      throw new IllegalArgumentException("resourceId is required");
    }
    this.role = builder.role;
    this.resourceType = builder.resourceType;
    this.resourceId = builder.resourceId;
  }

  public String role() {
    return role;
  }

  public String resourceType() {
    return resourceType;
  }

  public String resourceId() {
    return resourceId;
  }

  /** Create a new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builder for {@link CreateBindingParams}. */
  public static final class Builder {

    private String role;
    private String resourceType;
    private String resourceId;

    private Builder() {}

    public Builder role(String role) {
      this.role = role;
      return this;
    }

    public Builder resourceType(String resourceType) {
      this.resourceType = resourceType;
      return this;
    }

    public Builder resourceId(String resourceId) {
      this.resourceId = resourceId;
      return this;
    }

    public CreateBindingParams build() {
      return new CreateBindingParams(this);
    }
  }
}
