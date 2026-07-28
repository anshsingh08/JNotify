# Copilot Instructions for JNotify

## Build, test, and run commands

All commands are run from the repository root with the Maven wrapper.

- Build all modules (no tests):
  - `./mvnw -DskipTests compile`
- Package all modules:
  - `./mvnw -DskipTests package`
- Run all tests in the reactor:
  - `./mvnw test`
- Run tests for one module:
  - `./mvnw -pl jnotify-common test`
  - `./mvnw -pl jnotify-server -am test`
  - `./mvnw -pl jnotify-sdk -am test`
- Run a single test class:
  - `./mvnw -pl jnotify-common -Dtest=JnotifyCommonApplicationTests test`
  - For server/sdk single-test runs in reactor mode, include:
    - `-am -Dsurefire.failIfNoSpecifiedTests=false`
- Run server locally:
  - `./mvnw -pl jnotify-server spring-boot:run`
- Local Kafka dependencies:
  - `docker compose up -d`
  - `docker compose down`

Linting note: no dedicated lint plugin/config (Checkstyle/Spotless/PMD/SpotBugs) is currently configured in Maven.

## High-level architecture

This is a Maven multi-module project with a shared contract module and separate producer/consumer roles:

1. **`jnotify-common`**: shared notification contract (`NotificationRequest` record + `NotificationPriority` enum).
2. **`jnotify-server`**: Spring Boot service that:
   - creates Kafka topics in `KafkaConfig` (`notify.email.v1`, `notify.email.dlq.v1`),
   - consumes `NotificationRequest` from `notify.email.v1` in `NotificationConsumer`,
   - exposes `/test-notify` in `TestController` to publish sample notifications.
3. **`jnotify-sdk`**: client-facing module that publishes the same contract to Kafka (`NotificationClient`) and builds request payloads (`Email` helper).

Message flow:
- SDK or server test endpoint publishes `NotificationRequest` -> Kafka topic `notify.email.v1` -> server consumer receives and processes.

## Key repository-specific conventions

- Keep shared DTO/event contract types only in `jnotify-common` (`org.jnotify.common.model...`). Server and SDK import from there; do not duplicate models.
- Keep Kafka topic/group identifiers synchronized across:
  - `jnotify-server/src/main/java/.../KafkaConfig.java`
  - `jnotify-server/src/main/java/.../NotificationConsumer.java`
  - `jnotify-server/src/main/java/.../TestController.java`
  - `jnotify-sdk/src/main/java/.../NotificationClient.java`
- Keep Kafka JSON trusted package aligned with contract package in:
  - `jnotify-server/src/main/resources/application.properties`
  - currently: `spring.kafka.consumer.properties.spring.json.trusted.packages=org.jnotify.common.model`
- `jnotify-server` intentionally excludes JDBC autoconfiguration in `JnotifyServerApplication` (`DataSourceAutoConfiguration`), so treat it as Kafka-driven without DB wiring by default.
- SDK `Email.create(...)` generates a UUID automatically and defaults `priority` to `MEDIUM` when null; preserve this behavior unless intentionally changing API semantics.
