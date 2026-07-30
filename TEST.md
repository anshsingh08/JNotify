# JNotify Testing Guide

## 1. Start Infrastructure
Run Kafka, Zookeeper, and Mailpit:
```bash
docker compose up -d
```
Access Mailpit Web UI: `http://localhost:8025`

## 2. Build Project
Compile all modules and install to local `.m2`:
```bash
./mvnw clean install
```

## 3. Run Server
Start `jnotify-server` with `local` profile:
```bash
cd jnotify-server
../mvnw spring-boot:run -Dspring-boot.run.profiles=local
```
Server listen on port `8082`.

## 4. Send Test Notification
Trigger `TestController` via curl:
```bash
curl http://localhost:8082/test-notify
```

## 5. Verify in Mailpit
1. Open `http://localhost:8025` in browser.
2. Check for message from `Test Name <test-prefix@ansh.dev>`.
3. Subject: `Test Notification`.
4. Content: `Hello, World!`.

## 6. SDK Usage Pattern
Use `Email` builder in client code:
```java
NotificationRequest request = Email.to("recipient@example.com")
    .from("placements", "Career Cell")
    .subject("New Job Opening")
    .htmlContent("<h1>Internship Alert</h1>")
    .priority(NotificationPriority.HIGH)
    .build();

notificationClient.send(request);
```

## 7. Production Switch
To use Brevo SMTP:
1. Set `BREVO_USER` and `BREVO_PASS` env vars.
2. Run with `-Dspring-boot.run.profiles=prod`.
