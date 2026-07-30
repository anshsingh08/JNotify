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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;

public class NotificationClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);

    private final KafkaTemplate<String, NotificationRequest> kafkaTemplate;
    public static final String TOPIC = "notify.email.v1";

    public NotificationClient(KafkaTemplate<String, NotificationRequest> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void send(NotificationRequest request) {
        log.info("Publishing notification request to Kafka topic {}: id={}", TOPIC, request.messageId());
        try {
            kafkaTemplate.send(TOPIC, request.messageId().toString(), request)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Successfully published message to partition {} at offset {}",
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                    } else {
                        log.error("Failed to publish message: {}", ex.getMessage());
                    }
                });
        } catch (Exception e) {
            log.error("Error while sending notification request to Kafka: {}", e.getMessage());
            throw new RuntimeException("Notification Service Unavailable", e);
        }
    }
}
