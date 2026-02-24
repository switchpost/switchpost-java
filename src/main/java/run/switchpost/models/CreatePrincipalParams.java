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

import java.time.Instant;

/** Parameters for creating a principal. */
public final class CreatePrincipalParams {

  private final String type;
  private final String name;
  private final String email;
  private final String oauthProvider;
  private final String oauthSubject;
  private final Instant expiresAt;

  private CreatePrincipalParams(Builder builder) {
    if (builder.type == null || builder.type.isBlank()) {
      throw new IllegalArgumentException("type is required");
    }
    if (builder.name == null || builder.name.isBlank()) {
      throw new IllegalArgumentException("name is required");
    }
    this.type = builder.type;
    this.name = builder.name;
    this.email = builder.email;
    this.oauthProvider = builder.oauthProvider;
    this.oauthSubject = builder.oauthSubject;
    this.expiresAt = builder.expiresAt;
  }

  public String type() {
    return type;
  }

  public String name() {
    return name;
  }

  public String email() {
    return email;
  }

  public String oauthProvider() {
    return oauthProvider;
  }

  public String oauthSubject() {
    return oauthSubject;
  }

  public Instant expiresAt() {
    return expiresAt;
  }

  /** Create a new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builder for {@link CreatePrincipalParams}. */
  public static final class Builder {

    private String type;
    private String name;
    private String email;
    private String oauthProvider;
    private String oauthSubject;
    private Instant expiresAt;

    private Builder() {}

    public Builder type(String type) {
      this.type = type;
      return this;
    }

    public Builder name(String name) {
      this.name = name;
      return this;
    }

    public Builder email(String email) {
      this.email = email;
      return this;
    }

    public Builder oauthProvider(String oauthProvider) {
      this.oauthProvider = oauthProvider;
      return this;
    }

    public Builder oauthSubject(String oauthSubject) {
      this.oauthSubject = oauthSubject;
      return this;
    }

    public Builder expiresAt(Instant expiresAt) {
      this.expiresAt = expiresAt;
      return this;
    }

    public CreatePrincipalParams build() {
      return new CreatePrincipalParams(this);
    }
  }
}
