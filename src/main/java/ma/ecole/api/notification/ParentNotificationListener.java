package ma.ecole.api.notification;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ma.ecole.api.service.NotificationService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.notifications.enabled", havingValue = "true")
public class ParentNotificationListener {
    private final ObjectMapper json;
    private final NotificationService notifications;

    public ParentNotificationListener(ObjectMapper json, NotificationService notifications) {
        this.json = json;
        this.notifications = notifications;
    }

    @KafkaListener(topics = "${app.notifications.topic}")
    public void onMessage(String payload) throws JsonProcessingException {
        notifications.receive(json.readValue(payload, SchoolNotificationEvent.class));
    }
}
