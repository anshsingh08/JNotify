package org.jnotify.common.model;

import org.jnotify.common.model.enums.NotificationPriority;

import java.io.Serializable;
import java.util.Map;
import java.util.UUID;

public record NotificationRequest(
        UUID messageId,
        String senderPrefix, // prefix for sender email (managed domain model)
        String fromName,     // display identity
        String recipient,    // email address
        String subject,
        String htmlContent,
        NotificationPriority priority, // HIGH, MEDIUM, LOW
        Map<String, String> headers // e.g., {"system": "PMS", "type": "Alert"}
) implements Serializable {}
