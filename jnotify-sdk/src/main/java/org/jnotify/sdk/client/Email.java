/*
 * Copyright 2026 Ansh Singh
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.jnotify.sdk.client;

import org.jnotify.common.model.NotificationRequest;
import org.jnotify.common.model.enums.NotificationPriority;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class Email {

    private Email() {}

    public static NotificationRequest create(
            String recipient,
            String senderPrefix,
            String fromName,
            String subject,
            String htmlContent,
            NotificationPriority priority,
            Map<String, String> headers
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

    public static EmailBuilder to(String recipient) {
        return new EmailBuilder().recipient(recipient);
    }

    public static class EmailBuilder {
        private String recipient;
        private String senderPrefix;
        private String fromName;
        private String subject;
        private String htmlContent;
        private NotificationPriority priority;
        private final Map<String, String> headers = new LinkedHashMap<>();

        EmailBuilder() {}

        public EmailBuilder recipient(String recipient) { this.recipient = recipient; return this; }
        public EmailBuilder senderPrefix(String senderPrefix) { this.senderPrefix = senderPrefix; return this; }
        public EmailBuilder fromName(String fromName) { this.fromName = fromName; return this; }
        public EmailBuilder subject(String subject) { this.subject = subject; return this; }
        public EmailBuilder htmlContent(String htmlContent) { this.htmlContent = htmlContent; return this; }
        public EmailBuilder priority(NotificationPriority priority) { this.priority = priority; return this; }
        public EmailBuilder header(String key, String value) { this.headers.put(key, value); return this; }
        public EmailBuilder headers(Map<String, String> headers) { this.headers.putAll(headers); return this; }
        public EmailBuilder clearHeaders() { this.headers.clear(); return this; }

        public EmailBuilder from(String prefix, String name) {
            this.senderPrefix = prefix;
            this.fromName = name;
            return this;
        }

        public NotificationRequest build() {
            return Email.create(recipient, senderPrefix, fromName, subject, htmlContent, priority, headers);
        }
    }
}
