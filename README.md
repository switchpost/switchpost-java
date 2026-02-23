# SwitchPost Java SDK

Official Java client for the [SwitchPost](https://github.com/switchpost/switchpost) task scheduling platform.

## Requirements

- Java 17+
- No external HTTP dependencies (uses `java.net.http.HttpClient`)

## Installation

### Gradle (Kotlin DSL)

```kotlin
dependencies {
    implementation("run.switchpost:switchpost-java:0.0.0")
}
```

### Gradle (Groovy DSL)

```groovy
dependencies {
    implementation 'run.switchpost:switchpost-java:0.0.0'
}
```

### Maven

```xml
<dependency>
    <groupId>run.switchpost</groupId>
    <artifactId>switchpost-java</artifactId>
    <version>0.0.0</version>
</dependency>
```

## Quick Start

```java
import run.switchpost.SwitchPostClient;
import run.switchpost.models.*;

// Create a client (SwitchPost is self-hosted, so baseUrl is required)
SwitchPostClient client = SwitchPostClient.builder()
    .baseUrl("https://switchpost.example.com")
    .apiKey("sp_...")
    .build();

// Create a task
Task task = client.tasks().create(
    CreateTaskParams.builder()
        .name("send-email")
        .endpointUrl("https://example.com/api/send")
        .timeoutMs(30000)
        .build()
);

// Submit a run
TaskRun run = client.tasks().submitRun(task.id(),
    SubmitRunParams.builder()
        .payload(Map.of("to", "user@example.com", "subject", "Hello"))
        .build()
);

// Check run status
TaskRun status = client.runs().get(run.id());
System.out.println(status.status()); // PENDING, RUNNING, COMPLETED, FAILED, CANCELLED
```

## Authentication

SwitchPost supports two authentication methods:

### API Key (X-API-Key header)

```java
SwitchPostClient client = SwitchPostClient.builder()
    .baseUrl("https://switchpost.example.com")
    .apiKey("sp_...")
    .build();
```

### Bearer Token (Authorization header)

```java
SwitchPostClient client = SwitchPostClient.builder()
    .baseUrl("https://switchpost.example.com")
    .accessToken("eyJhbGci...")
    .build();
```

At least one of `apiKey()` or `accessToken()` must be provided. Both can be set simultaneously.

The base URL can also be set via the `SWITCHPOST_API_URL` environment variable.

## Configuration

| Option | Default | Description |
|--------|---------|-------------|
| `baseUrl()` | (required) | SwitchPost API base URL |
| `apiKey()` | `null` | API key for X-API-Key header |
| `accessToken()` | `null` | Bearer token for Authorization header |
| `timeout()` | `30s` | HTTP request timeout |
| `version()` | `0.0.0` | API version sent via `SwitchPost-Version` header |

## Resources

### Tasks

```java
// List tasks
ListResponse<Task> tasks = client.tasks().list(
    ListParams.builder().limit(10).offset(0).build()
);

// Get a task
Task task = client.tasks().get("tsk_...");

// Create a task
Task task = client.tasks().create(
    CreateTaskParams.builder()
        .name("send-email")
        .endpointUrl("https://example.com/api/send")
        .timeoutMs(30000)
        .retryPolicy(new RetryPolicy(3, 1000, 2.0, 60000))
        .successCodes(List.of(200L, 201L))
        .build()
);

// Update a task
Task task = client.tasks().update("tsk_...",
    UpdateTaskParams.builder()
        .endpointUrl("https://example.com/api/v2/send")
        .build()
);

// Delete a task
client.tasks().delete("tsk_...");

// Submit a run
TaskRun run = client.tasks().submitRun("tsk_...",
    SubmitRunParams.builder()
        .payload(Map.of("key", "value"))
        .webhookUrl("https://example.com/webhook")
        .build()
);
```

### Triggers

```java
// List triggers for a task
ItemsResponse<Trigger> triggers = client.triggers().list("tsk_...");

// Create a cron trigger
Trigger trigger = client.triggers().create("tsk_...",
    CreateTriggerParams.builder()
        .name("Every hour")
        .type("CRON")
        .schedule("0 * * * *")
        .timezone("UTC")
        .build()
);

// Update a trigger
Trigger updated = client.triggers().update("tsk_...", "trg_...",
    UpdateTriggerParams.builder()
        .enabled(false)
        .build()
);

// Delete a trigger
client.triggers().delete("tsk_...", "trg_...");
```

### Runs

```java
// List runs for a task (cursor-paginated)
CursorListResponse<TaskRun> runs = client.runs().list("tsk_...",
    CursorListParams.builder().limit(25).status("FAILED").build()
);

// Get a run
TaskRun run = client.runs().get("run_...");

// Cancel a run
TaskRun cancelled = client.runs().cancel("run_...");

// Retry a failed run
TaskRun retried = client.runs().retry("run_...");

// Get result metadata
TaskResultMeta result = client.runs().getResult("run_...");
```

### Attempts

```java
// List attempts for a run (cursor-paginated)
CursorListResponse<TaskRunAttempt> attempts = client.attempts().list("run_...");

// Get a specific attempt
TaskRunAttempt attempt = client.attempts().get("run_...", "att_...");
```

### Webhooks

```java
// List webhooks for a run
ItemsResponse<Webhook> webhooks = client.webhooks().list("run_...");

// Create a webhook
Webhook webhook = client.webhooks().create("run_...",
    CreateWebhookParams.builder()
        .url("https://example.com/webhook")
        .secret("my-secret")
        .build()
);

// Delete a webhook
client.webhooks().delete("run_...", "whk_...");
```

### Principals

```java
// List principals
ListResponse<Principal> principals = client.principals().list();

// Create an API key principal
CreatePrincipalResponse response = client.principals().create(
    CreatePrincipalParams.builder()
        .type("api_key")
        .name("CI/CD Pipeline")
        .build()
);
String rawApiKey = response.apiKey(); // Only returned once

// Delete a principal
client.principals().delete("prn_...");
```

### Bindings

```java
// List bindings for a principal
ItemsResponse<PolicyBinding> bindings = client.bindings().listForPrincipal("prn_...");

// Create a binding
PolicyBinding binding = client.bindings().createForPrincipal("prn_...",
    CreateBindingParams.builder()
        .role("admin")
        .resourceType("tenant")
        .resourceId("tnt_...")
        .build()
);

// Delete a binding
client.bindings().delete("bnd_...");
```

### Settings

```java
// Get tenant settings
TenantSettings settings = client.settings().get();

// Update tenant settings
TenantSettings updated = client.settings().update(settings);
```

### Admin

```java
// Get system settings (admin only)
SystemSettings settings = client.admin().getSettings();

// Create a tenant (admin only)
CreateTenantResponse response = client.admin().createTenant(
    CreateTenantParams.builder()
        .name("acme-corp")
        .displayName("Acme Corp")
        .build()
);
```

## Pagination

### Offset pagination (Tasks, Principals)

```java
// Manual pagination
ListResponse<Task> page = client.tasks().list(
    ListParams.builder().limit(10).offset(0).build()
);
page.items();  // List<Task>
page.total();  // total count
page.offset(); // current offset
page.limit();  // page size

// Auto-pagination (lazy -- fetches next page when current is exhausted)
client.tasks().listAutoPaging(
    ListParams.builder().limit(25).build()
).forEach(task -> System.out.println(task.name()));
```

### Cursor pagination (Runs, Attempts)

```java
// Manual pagination
CursorListResponse<TaskRun> page = client.runs().list("tsk_...",
    CursorListParams.builder().limit(25).build()
);
page.items();      // List<TaskRun>
page.hasMore();    // more pages?
page.nextCursor(); // cursor for next page

// Auto-pagination
client.runs().listAutoPaging("tsk_...").forEach(
    run -> System.out.println(run.status())
);
```

## Error Handling

```java
try {
    Task task = client.tasks().get("tsk_nonexistent");
} catch (NotFoundException e) {
    System.out.println(e.getMessage());    // Human-readable detail
    System.out.println(e.getStatusCode()); // 404
    System.out.println(e.getTitle());      // "Not Found"
    System.out.println(e.getInstance());   // URI of the occurrence
} catch (BadRequestException e) {
    // Validation errors
    e.getErrors().forEach(err ->
        System.out.printf("%s: %s%n", err.location(), err.message())
    );
} catch (RateLimitException e) {
    // 429 -- back off and retry
} catch (ApiException e) {
    // Any other API error
} catch (SwitchPostException e) {
    // Network or serialization error
}
```

### Exception Hierarchy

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
    InternalServerException (500+)
```

## Development

```bash
./gradlew build          # Build + test + spotless check
./gradlew test           # Run tests only
./gradlew spotlessApply  # Auto-format with google-java-format
```

## License

[Apache License 2.0](LICENSE)
