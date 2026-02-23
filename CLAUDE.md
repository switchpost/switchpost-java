# SwitchPost Java SDK

Official Java client for the SwitchPost API.

## Package

- **Group**: `run.switchpost`
- **Artifact**: `switchpost-java`
- **Min Java**: 17+
- **Build**: Gradle (Kotlin DSL) with `java-library` plugin
- **Dependencies**: `java.net.http.HttpClient` (JDK 11+), Jackson for JSON
- **Dev deps**: JUnit 5, AssertJ, WireMock

## Project Structure

```text
build.gradle.kts
settings.gradle.kts
src/
  main/java/run/switchpost/
    SwitchPostClient.java           # Main entry point (builder pattern)
    SwitchPostClientConfig.java     # Configuration record (apiKey, accessToken, baseUrl, timeout, version)
    errors/
      SwitchPostException.java      # Base exception (unchecked)
      ApiException.java             # HTTP errors (statusCode, title, type, instance, errors)
      BadRequestException.java      # 400
      AuthenticationException.java  # 401
      PermissionDeniedException.java # 403
      NotFoundException.java        # 404
      ConflictException.java        # 409
      UnprocessableEntityException.java # 422
      RateLimitException.java       # 429
      InternalServerException.java  # 500+
    models/
      AuditInfo.java                # Audit trail record (created_at, created_by, updated_at, updated_by)
      CreatedInfo.java              # Creation-only audit record
      ErrorResponse.java            # RFC 7807 error envelope with nested ErrorDetail
      ListResponse.java             # Generic offset-paginated list response (items, total, offset, limit)
      CursorListResponse.java       # Generic cursor-paginated list response (items, hasMore, nextCursor, prevCursor)
      ListParams.java               # Builder for offset pagination params
      CursorListParams.java         # Builder for cursor pagination params (after, before, limit, status)
      ItemsResponse.java            # Simple items wrapper (for triggers, webhooks, bindings)
      Task.java                     # Task record
      CreateTaskParams.java         # Builder -- name, endpointUrl required
      UpdateTaskParams.java         # Builder -- all optional
      Trigger.java                  # Trigger record
      CreateTriggerParams.java      # Builder -- name, type required
      UpdateTriggerParams.java      # Builder -- all optional
      TaskRun.java                  # Task run record
      SubmitRunParams.java          # Builder -- payload, webhookUrl
      TaskResultMeta.java           # Result metadata record
      TaskRunAttempt.java           # Run attempt record
      Webhook.java                  # Webhook record
      CreateWebhookParams.java      # Builder -- url required
      Principal.java                # Principal record
      CreatePrincipalParams.java    # Builder -- type, name required
      CreatePrincipalResponse.java  # Record -- principal + apiKey
      PolicyBinding.java            # RBAC binding record
      CreateBindingParams.java      # Builder -- role, resourceType, resourceId required
      TenantSettings.java           # Tenant settings record
      SystemSettings.java           # System settings record
      Tenant.java                   # Tenant record
      CreateTenantParams.java       # Builder -- name, displayName required
      CreateTenantResponse.java     # Record -- tenant + apiKey + principalId
      RateLimit.java                # Rate limit config record
      RetryPolicy.java              # Retry policy config record
    resources/
      TasksResource.java            # list, get, create, update, delete, submitRun, listAutoPaging
      TriggersResource.java         # list(taskId), get, create, update, delete
      RunsResource.java             # list(taskId), get, cancel, retry, getResult, listAutoPaging
      AttemptsResource.java         # list(runId), get, listAutoPaging
      WebhooksResource.java         # list(runId), create, delete
      PrincipalsResource.java       # list, get, create, delete, listAutoPaging
      BindingsResource.java         # listForPrincipal, createForPrincipal, delete
      SettingsResource.java         # get, update
      AdminResource.java            # getSettings, updateSettings, createTenant
    internal/
      JsonMapper.java               # Singleton ObjectMapper (snake_case, JavaTimeModule)
      HttpRequestBuilder.java       # Builds HttpRequest with auth/version headers
      ResponseHandler.java          # Parses responses, dispatches status-specific exceptions
      AutoPagingIterator.java       # Generic offset-based lazy page-fetching Iterator
      CursorPagingIterator.java     # Generic cursor-based lazy page-fetching Iterator
  test/java/run/switchpost/
    SwitchPostClientTest.java       # Builder validation, defaults, auth tests
    TasksResourceTest.java          # CRUD + auto-pagination tests
    PrincipalsResourceTest.java     # CRUD tests
    ErrorHandlingTest.java          # Status mapping, details, network errors
    TestFixtures.java               # Shared JSON fixtures and constants
```

## Commands

```bash
./gradlew build          # Build + test + spotless check
./gradlew test           # Run tests only
./gradlew check          # Lint + test
./gradlew spotlessApply  # Auto-format with google-java-format
./gradlew spotlessCheck  # Check formatting without fixing
```

Always run `./gradlew spotlessApply` before committing -- google-java-format
is opinionated and will reformat line breaks, ternaries, and chained calls.

## API Conventions (from OpenAPI spec)

- **Base URL**: Self-hosted (no default). Set via builder or `SWITCHPOST_API_URL` env var.
- **Auth**: `X-API-Key` header (API key) OR `Authorization: Bearer {token}` (OAuth/JWT). At least one required.
- **Versioning**: `SwitchPost-Version` header, pinned to the current API version in `SwitchPostClientConfig.DEFAULT_VERSION`. When the API version changes, update this constant to match. Users can override via `.version("YYYY-MM-DD")` on the builder.
- **Offset list responses**: `{"items": [...], "total": N, "offset": N, "limit": N}`
- **Cursor list responses**: `{"items": [...], "has_more": bool, "next_cursor": "...", "prev_cursor": "..."}`
- **Simple list responses**: `{"items": [...]}` (triggers, webhooks, bindings)
- **Error envelope**: RFC 7807 Problem Details -- `{"status": N, "title": "...", "detail": "...", "type": "...", "instance": "...", "errors": [...]}`
- **ID format**: Prefixed IDs -- `tsk_` for tasks, `trg_` for triggers, `run_` for runs, `att_` for attempts, `whk_` for webhooks, `prn_` for principals, `bnd_` for bindings

## SDK Design Patterns

### Client initialization

```java
SwitchPostClient client = SwitchPostClient.builder()
    .baseUrl("https://switchpost.example.com")
    .apiKey("sp_...")
    .build();

// With bearer token
SwitchPostClient client = SwitchPostClient.builder()
    .baseUrl("https://switchpost.example.com")
    .accessToken("eyJhbGci...")
    .build();

// With all options
SwitchPostClient client = SwitchPostClient.builder()
    .baseUrl("https://switchpost.example.com")
    .apiKey("sp_...")
    .timeout(Duration.ofSeconds(60))
    .version("2026-02-16")
    .build();
```

### Resource access (Stripe style)

```java
// List
ListResponse<Task> tasks = client.tasks().list(
    ListParams.builder().limit(10).offset(0).build()
);

// Get
Task task = client.tasks().get("tsk_4K7fR9pLm2nQwXvY8cJH3");

// Create
Task task = client.tasks().create(
    CreateTaskParams.builder()
        .name("send-email")
        .endpointUrl("https://example.com/api/send")
        .build()
);

// Update
Task task = client.tasks().update("tsk_...",
    UpdateTaskParams.builder()
        .endpointUrl("https://example.com/api/v2/send")
        .build()
);

// Delete
client.tasks().delete("tsk_...");
```

### Error handling

```java
try {
    Task task = client.tasks().get("tsk_nonexistent");
} catch (NotFoundException e) {
    System.out.println(e.getMessage());    // Human-readable detail
    System.out.println(e.getStatusCode()); // 404
    System.out.println(e.getTitle());      // "Not Found"
    System.out.println(e.getInstance());   // URI of the specific occurrence
} catch (ApiException e) {
    // Any other API error
}
```

### Exception hierarchy

```
SwitchPostException (base, unchecked)
  ApiException
    BadRequestException (400)
    AuthenticationException (401)
    PermissionDeniedException (403)
    NotFoundException (404)
    ConflictException (409)
    UnprocessableEntityException (422)
    RateLimitException (429)
    InternalServerException (500)
```

## Style

- Java 17+ -- use records for immutable data
- Builder pattern for params and client config
- `java.net.http.HttpClient` -- no OkHttp or Apache dependency
- Jackson for JSON serialization with snake_case naming strategy
- `@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)` on models
- `@JsonIgnoreProperties(ignoreUnknown = true)` on all records
- Unchecked exceptions (not checked) for API errors
- Follow Stripe Java SDK patterns for naming and structure
- All public types and methods have Javadoc
- google-java-format via Spotless -- `./gradlew spotlessApply`
- JUnit 5 + AssertJ for testing, WireMock for HTTP mocking

## Implementation Notes

### Jackson patterns

- Records deserialize out of the box with `@JsonNaming(SnakeCaseStrategy)` -- no `@JsonCreator` needed
- Global `ObjectMapper` in `JsonMapper` sets `SNAKE_CASE` naming + `NON_NULL` inclusion + `JavaTimeModule` for `Instant`

### Params serialization

- Params classes use builder pattern (not records) so they can't rely on Jackson auto-serialization
- Resource methods serialize params to `Map<String, Object>` explicitly, then pass to `JsonMapper.instance().writeValueAsString(map)`

### Generic deserialization

- `ListResponse<T>` and `CursorListResponse<T>` require a `JavaType` at runtime due to type erasure:
  ```java
  JavaType type = JsonMapper.instance().getTypeFactory()
      .constructParametricType(ListResponse.class, Task.class);
  ```

### Pagination

- **Offset pagination**: Tasks, Principals use `ListResponse<T>` with `items`, `total`, `offset`, `limit`
- **Cursor pagination**: Runs, Attempts use `CursorListResponse<T>` with `items`, `has_more`, `next_cursor`, `prev_cursor`
- **Simple lists**: Triggers, Webhooks, Bindings use `ItemsResponse<T>` with just `items`

### HTTP quirks

- `HttpRequest.Builder` has no `.patch()` shorthand -- use `.method("PATCH", BodyPublishers.ofString(json))`
- `HttpClient.send()` throws checked `IOException` + `InterruptedException` -- each resource wraps them in `SwitchPostException` via a `send()` helper that also restores the interrupt flag

### Auth

- Both `X-API-Key` and `Authorization: Bearer` headers are set if both are provided
- At least one must be provided at build time

### WireMock 3.x

- Group ID is `org.wiremock` (not `com.github.tomakehurst`) but static stub methods still import from `com.github.tomakehurst.wiremock.client.WireMock`
- `@WireMockTest` on the class + `WireMockRuntimeInfo` param in `@BeforeEach` -- no manual server lifecycle

## Testing

- Tests across 4 test classes
- WireMock stubs validate request headers (X-API-Key, SwitchPost-Version, Content-Type) and body (via `matchingJsonPath`)
- `TestFixtures` provides reusable JSON strings for all response types

## Reference

- OpenAPI spec: `openapi.json` in repo root
- The spec is the source of truth for all types, endpoints, and error shapes
