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

import java.util.LinkedHashMap;
import java.util.Map;

/** Parameters for offset-paginated list endpoints. */
public final class ListParams {

  private final Integer offset;
  private final Integer limit;

  private ListParams(Builder builder) {
    this.offset = builder.offset;
    this.limit = builder.limit;
  }

  /** Number of items to skip. */
  public Integer offset() {
    return offset;
  }

  /** Maximum number of items to return. */
  public Integer limit() {
    return limit;
  }

  /** Convert non-null parameters to a query parameter map for the HTTP request. */
  public Map<String, String> toQueryParams() {
    var params = new LinkedHashMap<String, String>();
    if (offset != null) params.put("offset", offset.toString());
    if (limit != null) params.put("limit", limit.toString());
    return params;
  }

  /** Create a new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builder for {@link ListParams}. */
  public static final class Builder {

    private Integer offset;
    private Integer limit;

    private Builder() {}

    /** Set the number of items to skip. */
    public Builder offset(int offset) {
      this.offset = offset;
      return this;
    }

    /** Set the maximum number of items to return (1-200). */
    public Builder limit(int limit) {
      this.limit = limit;
      return this;
    }

    /** Build the {@link ListParams}. */
    public ListParams build() {
      return new ListParams(this);
    }
  }
}
