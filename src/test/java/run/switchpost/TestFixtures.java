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

/** Shared test data and helper methods. */
public final class TestFixtures {

  public static final String TEST_API_KEY = "sp_test_abcdefghijklmnopqrst";
  public static final String TEST_BASE_URL = "http://localhost:8080";
  public static final String TASK_ID = "tsk_4K7fR9pLm2nQwXvY8cJH3";
  public static final String TRIGGER_ID = "trg_7mN3pR9xK2wLvY8cJH4fQ";
  public static final String RUN_ID = "run_9xK2wLvY8cJH4fQ7mN3pR";
  public static final String ATTEMPT_ID = "att_2nQwXvY8cJH34K7fR9pLm";
  public static final String WEBHOOK_ID = "whk_8cJH34K7fR9pLm2nQwXv";
  public static final String PRINCIPAL_ID = "prn_pLm2nQwXvY8cJH34K7fR";
  public static final String BINDING_ID = "bnd_Y8cJH34K7fR9pLm2nQwX";

  private TestFixtures() {}

  /** JSON string for a single Task response. */
  public static String taskJson() {
    return """
        {
          "id": "tsk_4K7fR9pLm2nQwXvY8cJH3",
          "name": "send-email",
          "endpoint_url": "https://example.com/api/send",
          "timeout_ms": 30000,
          "retry_policy": {
            "max_attempts": 3,
            "initial_delay_ms": 1000,
            "multiplier": 2.0,
            "max_delay_ms": 60000
          },
          "success_codes": [200, 201],
          "permanent_failure_codes": [400, 422],
          "store_response": true,
          "result_ttl_seconds": 86400,
          "max_concurrency": 10,
          "rate_limit": {"max_per_second": 100},
          "audit": {
            "created_at": "2025-01-15T10:30:00Z",
            "created_by": "prn_abc123",
            "updated_at": "2025-01-15T10:30:00Z",
            "updated_by": "prn_abc123"
          }
        }
        """;
  }

  /** JSON string for a second task (used in pagination tests). */
  public static String taskJson2() {
    return """
        {
          "id": "tsk_5L8gS0qMn3oRxYwZ9dKI4",
          "name": "process-webhook",
          "endpoint_url": "https://example.com/api/webhook",
          "timeout_ms": 15000,
          "retry_policy": {
            "max_attempts": 5,
            "initial_delay_ms": 500,
            "multiplier": 1.5,
            "max_delay_ms": 30000
          },
          "success_codes": [200],
          "permanent_failure_codes": [400],
          "store_response": false,
          "audit": {
            "created_at": "2025-02-01T12:00:00Z",
            "created_by": "prn_def456",
            "updated_at": "2025-02-01T12:00:00Z",
            "updated_by": "prn_def456"
          }
        }
        """;
  }

  /** JSON string for a list of tasks (single item). */
  public static String taskListJson() {
    return """
        {
          "items": [%s],
          "total": 1,
          "offset": 0,
          "limit": 50
        }
        """
        .formatted(taskJson());
  }

  /** JSON string for a paginated list of tasks. */
  public static String taskListJson(String dataJson, int offset, int limit, int total) {
    return """
        {
          "items": [%s],
          "total": %d,
          "offset": %d,
          "limit": %d
        }
        """
        .formatted(dataJson, total, offset, limit);
  }

  /** JSON string for an empty offset list response. */
  public static String emptyListJson() {
    return """
        {
          "items": [],
          "total": 0,
          "offset": 0,
          "limit": 50
        }
        """;
  }

  /** JSON string for a single TaskRun response. */
  public static String taskRunJson() {
    return """
        {
          "id": "run_9xK2wLvY8cJH4fQ7mN3pR",
          "task_id": "tsk_4K7fR9pLm2nQwXvY8cJH3",
          "trigger_id": "trg_7mN3pR9xK2wLvY8cJH4fQ",
          "status": "COMPLETED",
          "max_attempts": 3,
          "endpoint_url": "https://example.com/api/send",
          "priority": 0,
          "created": {
            "created_at": "2025-01-15T10:30:00Z",
            "created_by": "prn_abc123"
          }
        }
        """;
  }

  /** JSON string for a single Principal response. */
  public static String principalJson() {
    return """
        {
          "id": "prn_pLm2nQwXvY8cJH34K7fR",
          "type": "api_key",
          "name": "Production Backend",
          "key_prefix": "sp_",
          "audit": {
            "created_at": "2025-01-15T10:30:00Z",
            "created_by": "prn_abc123",
            "updated_at": "2025-01-15T10:30:00Z",
            "updated_by": "prn_abc123"
          }
        }
        """;
  }

  /** JSON string for a list of principals (single item). */
  public static String principalListJson() {
    return """
        {
          "items": [%s],
          "total": 1,
          "offset": 0,
          "limit": 50
        }
        """
        .formatted(principalJson());
  }

  /** JSON string for a CreatePrincipalResponse. */
  public static String createPrincipalResponseJson() {
    return """
        {
          "principal": %s,
          "api_key": "sp_test_abcdef1234567890xyzw"
        }
        """
        .formatted(principalJson());
  }

  /** JSON string for an error response (RFC 7807). */
  public static String errorJson(String title, String detail, int status) {
    return """
        {
          "type": "about:blank",
          "title": "%s",
          "detail": "%s",
          "status": %d,
          "instance": "/tasks/tsk_4K7fR9pLm2nQwXvY8cJH3"
        }
        """
        .formatted(title, detail, status);
  }

  /** JSON string for an error response with validation details. */
  public static String errorWithDetailsJson() {
    return """
        {
          "type": "about:blank",
          "title": "Bad Request",
          "detail": "Validation failed",
          "status": 400,
          "instance": "/tasks",
          "errors": [
            {
              "location": "body.name",
              "message": "Name must be at least 1 character",
              "value": ""
            }
          ]
        }
        """;
  }
}
