package org.jnotify.sdk.config;

import org.jnotify.common.model.NotificationRequest;
import org.jnotify.sdk.client.NotificationClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.KafkaTemplate;

@AutoConfiguration
public class JNotifyAutoConfig {

    @Bean
    @ConditionalOnMissingBean
    public NotificationClient notificationClient(KafkaTemplate<String, NotificationRequest> kafkaTemplate) {
        return new NotificationClient(kafkaTemplate);
    }
}
