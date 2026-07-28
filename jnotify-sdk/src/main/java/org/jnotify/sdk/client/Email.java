package org.jnotify.sdk.client;

import lombok.Builder;
import lombok.Singular;
import org.jnotify.common.model.NotificationRequest;
import org.jnotify.common.model.enums.NotificationPriority;

import java.util.Map;
import java.util.UUID;

public class Email {

    @Builder(builderClassName = "EmailBuilder", setterPrefix = "")
    public static NotificationRequest create(
            String recipient,
            String senderPrefix,
            String fromName,
            String subject,
            String htmlContent,
            NotificationPriority priority,
            @Singular Map<String, String> headers
    ) {
        if (senderPrefix == null || senderPrefix.isBlank()) {
            throw new IllegalArgumentException("senderPrefix cannot be null or blank");
        }
        return new NotificationRequest(
                UUID.randomUUID(),
                senderPrefix,
                fromName,
                recipient,
                subject,
                htmlContent,
                priority == null ? NotificationPriority.MEDIUM : priority,
                headers
        );
    }

    /**
     * Start building a notification request by specifying the recipient.
     * Matches the pattern in TEST.md
     */
    public static EmailBuilder to(String recipient) {
        return builder().recipient(recipient);
    }

    // Custom builder to support the .from(prefix, name) method
    public static class EmailBuilder {
        public EmailBuilder from(String prefix, String name) {
            this.senderPrefix = prefix;
            this.fromName = name;
            return this;
        }
    }
}
