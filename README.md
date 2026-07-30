# JNotify

An asynchronous email notification service built on Apache Kafka. JNotify decouples email delivery from application logic — producers publish a message to a Kafka topic, and JNotify handles all SMTP delivery.

**Authors:** Ansh Singh  
**License:** Apache License 2.0  
**Java:** 21 | **Spring Boot:** 4.0.5 | **Build:** Maven

---

## Modules

| Module | Artifact | Role |
|---|---|---|
| `jnotify-common` | `org.jnotify:jnotify-common` | Shared `NotificationRequest` record and `NotificationPriority` enum |
| `jnotify-sdk` | `org.jnotify:jnotify-sdk` | Spring Boot auto-configured producer library |
| `jnotify-server` | `org.jnotify:jnotify-server` | Kafka consumer + SMTP delivery service |

---

## Quick Start (Local)

**Prerequisites:** Docker, Java 21, Maven

```bash
# 1. Start Kafka + Mailpit
docker compose up -d

# 2. Build and install all modules
./mvnw clean install -DskipTests

# 3. Run the server (spring.profiles.active=local is default)
./mvnw -pl jnotify-server spring-boot:run
```

Emails sent in local mode are captured by Mailpit. Open `http://localhost:8025` to view them.

---

## SDK Usage

Add `jnotify-sdk` as a Maven dependency, then inject and use `NotificationClient`:

```java
@Service
public class MyService {
    private final NotificationClient notificationClient;

    public MyService(NotificationClient notificationClient) {
        this.notificationClient = notificationClient;
    }

    public void notifyUser(String email) {
        NotificationRequest req = Email.to(email)
            .from("noreply", "My App")
            .subject("Hello")
            .htmlContent("<p>Your action was processed.</p>")
            .priority(NotificationPriority.HIGH)
            .build();

        notificationClient.send(req);
    }
}
```

No additional configuration is required beyond standard Spring Kafka bootstrap server properties.

---

## Configuration

The server supports two profiles:

**Local (`application-local.properties`)** — Mailpit on `localhost:1025`, no auth.

**Production (`application-prod.properties`)** — Brevo SMTP relay on `smtp-relay.brevo.com:587`, STARTTLS. Requires environment variables:

```bash
BREVO_USER=your-brevo-login
BREVO_PASS=your-brevo-smtp-key
```

To run in production mode:

```bash
SPRING_PROFILES_ACTIVE=prod ./mvnw -pl jnotify-server spring-boot:run
```

---

## Architecture

```
Producer (any Spring Boot app)
    │  NotificationRequest (JSON over Kafka)
    ▼
Topic: notify.email.v1  (3 partitions)
    │
    ▼
NotificationConsumer (concurrency=3)
    │
    ▼
Mailer (simple-java-mail)  →  SMTP  →  Inbox
```

A dead-letter topic (`notify.email.dlq.v1`) receives messages that fail delivery after retries.

---

## Local Infrastructure

`compose.yaml` provides:

| Service | Port | Purpose |
|---|---|---|
| Zookeeper | — | Kafka coordination |
| Kafka | `9092` | Message broker |
| Mailpit | `1025` (SMTP), `8025` (UI) | Local email capture |

---

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) for the full text.
