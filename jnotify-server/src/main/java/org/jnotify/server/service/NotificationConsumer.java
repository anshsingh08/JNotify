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

package org.jnotify.server.service;

import org.jnotify.common.model.NotificationRequest;
import org.simplejavamail.api.mailer.Mailer;
import org.simplejavamail.email.EmailBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);

    private final Mailer mailer;

    public NotificationConsumer(Mailer mailer) {
        this.mailer = mailer;
    }

    @Value("${jnotify.smtp.domain}")
    private String domain;

    @KafkaListener(topics = "notify.email.v1", groupId = "jnotify-main-group", concurrency = "3")
    public void consume(NotificationRequest request) {
        log.info("Received notification event: {} for recipient: {}", request.messageId(), request.recipient());

        if (request.senderPrefix() == null || request.senderPrefix().isBlank()) {
            log.error("Strict Reject: senderPrefix is missing in consumed message: {}", request.messageId());
            throw new IllegalArgumentException("senderPrefix is missing");
        }

        String fromEmail = request.senderPrefix() + "@" + domain;

        var email = EmailBuilder.startingBlank()
                .from(request.fromName(), fromEmail)
                .to(request.recipient())
                .withSubject(request.subject())
                .withHTMLText(request.htmlContent())
                .buildEmail();

        mailer.sendMail(email);
        log.info("Successfully sent email for messageId: {}", request.messageId());
    }
}
