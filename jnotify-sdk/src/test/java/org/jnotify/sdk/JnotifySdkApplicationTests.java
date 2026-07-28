package org.jnotify.sdk;

import org.jnotify.common.model.NotificationRequest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.kafka.core.KafkaTemplate;

@SpringBootTest
class JnotifySdkApplicationTests {

    @MockitoBean
    private KafkaTemplate<String, NotificationRequest> kafkaTemplate;

    @Test
    void contextLoads() {
    }

}
