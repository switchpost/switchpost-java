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

/** Parameters for cursor-paginated list endpoints. */
public final class CursorListParams {

  private final String after;
  private final String before;
  private final Integer limit;
  private final String status;

  private CursorListParams(Builder builder) {
    this.after = builder.after;
    this.before = builder.before;
    this.limit = builder.limit;
    this.status = builder.status;
  }

  /** Opaque cursor for the next page. */
  public String after() {
    return after;
  }

  /** Opaque cursor for the previous page. */
  public String before() {
    return before;
  }

  /** Maximum number of items to return. */
  public Integer limit() {
    return limit;
  }

  /** Filter by status. */
  public String status() {
    return status;
  }

  /** Convert non-null parameters to a query parameter map for the HTTP request. */
  public Map<String, String> toQueryParams() {
    var params = new LinkedHashMap<String, String>();
    if (after != null) params.put("after", after);
    if (before != null) params.put("before", before);
    if (limit != null) params.put("limit", limit.toString());
    if (status != null) params.put("status", status);
    return params;
  }

  /** Create a new builder. */
  public static Builder builder() {
    return new Builder();
  }

  /** Builder for {@link CursorListParams}. */
  public static final class Builder {

    private String after;
    private String before;
    private Integer limit;
    private String status;

    private Builder() {}

    /** Set the cursor for the next page. */
    public Builder after(String after) {
      this.after = after;
      return this;
    }

    /** Set the cursor for the previous page. */
    public Builder before(String before) {
      this.before = before;
      return this;
    }

    /** Set the maximum number of items to return (1-200). */
    public Builder limit(int limit) {
      this.limit = limit;
      return this;
    }

    /** Filter by run status. */
    public Builder status(String status) {
      this.status = status;
      return this;
    }

    /** Build the {@link CursorListParams}. */
    public CursorListParams build() {
      return new CursorListParams(this);
    }
  }
}
