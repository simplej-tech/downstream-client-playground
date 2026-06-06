# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build commands

Multi-module Gradle project (Groovy DSL). Java 21 toolchain. Three independently-published client libraries.

```bash
./gradlew build                              # generate (OpenAPI) + compile + jar all modules
./gradlew :bio-query-client:compileJava      # compile one module
./gradlew :match-client:openApiGenerate      # (re)generate okhttp-gson sources for one module
./gradlew publishToMavenLocal                # publish all three to ~/.m2
```

The sole consumer of these libs is `downstream-router` (the consumer-side app in the playground stack — it reads `standard-downstream` from Kafka and calls these three HTTP clients in sequence under a circuit-breaker + backpressure layer). The router app (`main-router`) and the publisher (`publisher-cli`) never touch these libs.

After any change here, run `./gradlew publishToMavenLocal` and then `cd ../downstream-router && ./gradlew build --refresh-dependencies` so the consumer picks up the new jars.

The mock HTTP backend that satisfies the three endpoints (`/process`, `/match`, `/social`) lives in the sibling repo `downstream-service`. Coordinate request/response shape changes here with the controller/DTOs in that repo.

## Architecture

Three Spring Boot 3.x auto-configured HTTP client libraries, deliberately heterogeneous so a consumer's circuit-breaker layer has to cope with different failure shapes. `rootProject.name = 'downstream-clients'`; modules: `bio-query-client`, `match-client`, `social-client`. Common build config (Java 21, `maven-publish` with `artifactId = project.name`, `-parameters`) lives in the root `subprojects {}` block; the OpenAPI Generator plugin is declared `apply false` at the root and applied in the two OpenAPI modules.

### `bio-query-client` — hand-written over Elasticsearch RestClient

- `BioQueryClient` interface (`ProcessResponse process(ProcessRequest)`), `BioQueryClientImpl` using the **low-level `org.elasticsearch.client.RestClient`** (`performRequest`).
- The ES client throws `ResponseException` (an `IOException`) for any non-2xx. The impl splits this: 5xx / `IOException` → `BioQueryException` (recordable), 4xx → `BioQueryClientErrorException` (not recordable). Consumers configure their breaker to record only `BioQueryException`.
- `BioQueryConfig` (`@ConditionalOnProperty("app.bio.host")`) registers a `bioRestClient` (ES `RestClient` from `app.bio.{host,port,scheme}`) + a `BioQueryClient` bean, both `@ConditionalOnMissingBean`.

### `match-client` / `social-client` — OpenAPI-generated (okhttp-gson)

- Spec at `src/main/resources/openapi/{match,social}.yaml`; `openApiGenerate` produces the client into `build/generated` with `library = 'okhttp-gson'` (the default `java` generator library). Generated `apiPackage`/`modelPackage`/`invokerPackage` are under `com.example.{match,social}.*`; `compileJava` and `sourcesJar` depend on `openApiGenerate`, and the generated dir is added to `sourceSets.main.java`.
- The generated API method throws a **checked `ApiException`** (`com.example.{match,social}.invoker.ApiException`, with `getCode()`). Each module hand-writes a thin seam so the generated types don't leak to consumers:
  - interface (`MatchClient` / `SocialClient`) + hand DTOs (`MatchRequest`/`MatchResponse`, `SocialRequest`/`SocialResponse`)
  - `…ClientImpl` adapter delegating to the generated `…Api`, mapping DTOs to/from generated models, and wrapping `ApiException` in `MatchException`/`SocialException` (preserving it as the cause so a consumer can classify by `getCode()`).
  - `…Config` (`@ConditionalOnProperty("app.{match,social}.base-url")`) builds the generated `ApiClient` (base path) + `…Api` + the client bean, all `@ConditionalOnMissingBean`.

### Auto-configuration

Each module ships `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` listing its `…Config`. The whole config is dormant until its base-url/host property is set. `@ConditionalOnMissingBean` on the client bean lets a consumer wrap the impl (e.g., with circuit breaking) — declaring its own client bean suppresses the lib default while the lib's collaborator bean (`bioRestClient` / `matchApi` / `socialApi`) stays available to wrap.

## Conventions

- **Groovy Gradle DSL** (`build.gradle`, not `.kts`).
- **Hardcoded versions** (no version catalog). Pinned: `spring-boot 3.3.5`, `elasticsearch-rest-client 8.15.3`, `okhttp 4.12.0`, `gson 2.11.0`, `gson-fire 1.9.0`, `jakarta.annotation-api 2.1.1`, `jackson-databind 2.17.2`.
- **OpenAPI clients keep distinct `invokerPackage`s** (so `ApiException` is a different type per module — consumers check both). Don't merge them into a shared invoker.
- **`@Autowired` fields (not `@Bean` params) for collaborator beans in `@Configuration`.**

## When making changes

- **Changing a generated client's spec**: edit the `.yaml`, re-run `openApiGenerate`, and update the hand-written adapter/DTOs + any consumer-side decorator if the method shape changed.
- **Wire DTOs are a contract**: coordinate `ProcessRequest`/match/social request shapes with both ends — the server side in `downstream-service` (its `ProcessController` and inner request records) AND the consumer side in `downstream-router` (the listener constructs these DTOs at the call site).
- **After any change**: `./gradlew publishToMavenLocal` here, then `./gradlew build --refresh-dependencies` in `downstream-router`.
