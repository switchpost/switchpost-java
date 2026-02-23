Update the Java SDK to match the current `openapi.json`.

## Context

The `openapi.json` in the repo root is the **single source of truth** for all types, endpoints, and error shapes. When it changes, the SDK source and tests must be updated to match.

## Instructions

1. **Read the OpenAPI spec** — Read `openapi.json` in full. Parse every path, operation, request body, response schema, and component schema. Pay close attention to:
   - New or removed endpoints (paths + HTTP methods)
   - New or removed fields on existing schemas
   - Changed field types, nullability, required/optional status
   - Changes to the `info.version` field

2. **Diff against existing source** — Read every file under `src/main/java/run/switchpost/` and compare against the spec. Categorize changes:
   - **Models** (`models/*.java`): records, enums, param builders, response records
   - **Resources** (`resources/*.java`): HTTP methods, URL paths, request/response types
   - **Client** (`SwitchPostClient.java`): new resource accessors
   - **Config** (`SwitchPostClientConfig.java`): `DEFAULT_VERSION` must match `info.version`

3. **Apply changes** — For each difference found:

   ### New endpoint
   - Add or update the resource class in `resources/`
   - Add a resource accessor method in `SwitchPostClient.java` if it's a new resource group
   - Create param/response model classes in `models/` as needed

   ### New or changed schema
   - Update the corresponding Java record in `models/`
   - If a field was added: add it to the record, ensure `@JsonIgnoreProperties(ignoreUnknown = true)` is present
   - If a field was removed: remove it from the record
   - If a field's type changed: update the type

   ### API version change
   - Update `DEFAULT_VERSION` in `SwitchPostClientConfig.java`

   ### Removed endpoint
   - Remove the corresponding method from the resource class
   - Remove the resource accessor from `SwitchPostClient.java` if the entire resource group is gone
   - Remove orphaned param/response models

4. **Update tests** — Read every file under `src/test/java/run/switchpost/` and update:
   - `TestFixtures.java`: update JSON fixtures to match new schemas
   - Resource test classes: add tests for new endpoints, update for changed schemas
   - Ensure WireMock stubs match the new request/response shapes

5. **Preserve conventions** — All changes must follow existing patterns:
   - Records with `@JsonNaming(SnakeCaseStrategy.class)` and `@JsonIgnoreProperties(ignoreUnknown = true)`
   - Builder pattern for param classes (not records)
   - Params serialized to `Map<String, Object>` in resource methods
   - `JavaType` for generic `ListResponse<T>` and `CursorListResponse<T>` deserialization
   - `HttpRequest.Builder.method("PATCH", ...)` for PATCH endpoints
   - Unchecked exceptions extending `ApiException`
   - WireMock `@WireMockTest` with `stubFor`/`verify` patterns

6. **Format and verify** — Run:
   ```
   ./gradlew spotlessApply
   ./gradlew build
   ```
   Fix any compilation errors or test failures before finishing.

7. **Update README.md** — Update `README.md` to reflect the current state of the SDK.

8. **Update CLAUDE.md** — Update `CLAUDE.md` to reflect structural changes.

## What NOT to change

- Do not modify `internal/` classes unless the spec introduces a fundamentally new pattern
- Do not modify `errors/` unless new HTTP status codes need mapping
- Do not change the build configuration (`build.gradle.kts`, `settings.gradle.kts`)
- Do not change the test infrastructure — only test content

## Output

When done, provide a summary of all changes made, grouped by category (models, resources, tests, config).
