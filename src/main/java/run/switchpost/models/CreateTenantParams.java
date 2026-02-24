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

/** Parameters for creating a tenant (admin only). */
public final class CreateTenantParams {

  private final String name;
  private final String displayName;

  private CreateTenantParams(Builder builder) {
    if (builder.name == null || builder.name.isBlank()) {
      throw new IllegalArgumentException("name is required");
    }
    if (builder.displayName == null || builder.displayName.isBlank()) {
      throw new IllegalArgumentException("displayName is required");
    }
    this.name = builder.name;
    this.displayName = builder.displayName;
  }

  public String name() {
    return name;
  }

  public String displayName() {
    return displayName;
  }

  /** Create a new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builder for {@link CreateTenantParams}. */
  public static final class Builder {

    private String name;
    private String displayName;

    private Builder() {}

    public Builder name(String name) {
      this.name = name;
      return this;
    }

    public Builder displayName(String displayName) {
      this.displayName = displayName;
      return this;
    }

    public CreateTenantParams build() {
      return new CreateTenantParams(this);
    }
  }
}
