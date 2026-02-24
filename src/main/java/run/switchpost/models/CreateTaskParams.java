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

import java.util.List;

/** Parameters for creating a task. */
public final class CreateTaskParams {

  private final String name;
  private final String endpointUrl;
  private final Long timeoutMs;
  private final RetryPolicy retryPolicy;
  private final List<Long> successCodes;
  private final List<Long> permanentFailureCodes;
  private final Boolean storeResponse;
  private final Long resultTtlSeconds;
  private final Long maxConcurrency;
  private final RateLimit rateLimit;

  private CreateTaskParams(Builder builder) {
    if (builder.name == null || builder.name.isBlank()) {
      throw new IllegalArgumentException("name is required");
    }
    if (builder.endpointUrl == null || builder.endpointUrl.isBlank()) {
      throw new IllegalArgumentException("endpointUrl is required");
    }
    this.name = builder.name;
    this.endpointUrl = builder.endpointUrl;
    this.timeoutMs = builder.timeoutMs;
    this.retryPolicy = builder.retryPolicy;
    this.successCodes = builder.successCodes;
    this.permanentFailureCodes = builder.permanentFailureCodes;
    this.storeResponse = builder.storeResponse;
    this.resultTtlSeconds = builder.resultTtlSeconds;
    this.maxConcurrency = builder.maxConcurrency;
    this.rateLimit = builder.rateLimit;
  }

  public String name() {
    return name;
  }

  public String endpointUrl() {
    return endpointUrl;
  }

  public Long timeoutMs() {
    return timeoutMs;
  }

  public RetryPolicy retryPolicy() {
    return retryPolicy;
  }

  public List<Long> successCodes() {
    return successCodes;
  }

  public List<Long> permanentFailureCodes() {
    return permanentFailureCodes;
  }

  public Boolean storeResponse() {
    return storeResponse;
  }

  public Long resultTtlSeconds() {
    return resultTtlSeconds;
  }

  public Long maxConcurrency() {
    return maxConcurrency;
  }

  public RateLimit rateLimit() {
    return rateLimit;
  }

  /** Create a new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builder for {@link CreateTaskParams}. */
  public static final class Builder {

    private String name;
    private String endpointUrl;
    private Long timeoutMs;
    private RetryPolicy retryPolicy;
    private List<Long> successCodes;
    private List<Long> permanentFailureCodes;
    private Boolean storeResponse;
    private Long resultTtlSeconds;
    private Long maxConcurrency;
    private RateLimit rateLimit;

    private Builder() {}

    public Builder name(String name) {
      this.name = name;
      return this;
    }

    public Builder endpointUrl(String endpointUrl) {
      this.endpointUrl = endpointUrl;
      return this;
    }

    public Builder timeoutMs(long timeoutMs) {
      this.timeoutMs = timeoutMs;
      return this;
    }

    public Builder retryPolicy(RetryPolicy retryPolicy) {
      this.retryPolicy = retryPolicy;
      return this;
    }

    public Builder successCodes(List<Long> successCodes) {
      this.successCodes = successCodes;
      return this;
    }

    public Builder permanentFailureCodes(List<Long> permanentFailureCodes) {
      this.permanentFailureCodes = permanentFailureCodes;
      return this;
    }

    public Builder storeResponse(boolean storeResponse) {
      this.storeResponse = storeResponse;
      return this;
    }

    public Builder resultTtlSeconds(long resultTtlSeconds) {
      this.resultTtlSeconds = resultTtlSeconds;
      return this;
    }

    public Builder maxConcurrency(long maxConcurrency) {
      this.maxConcurrency = maxConcurrency;
      return this;
    }

    public Builder rateLimit(RateLimit rateLimit) {
      this.rateLimit = rateLimit;
      return this;
    }

    public CreateTaskParams build() {
      return new CreateTaskParams(this);
    }
  }
}
