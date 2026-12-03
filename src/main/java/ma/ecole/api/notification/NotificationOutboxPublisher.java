package ma.ecole.api.notification;

import ma.ecole.api.repository.NotificationOutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
@ConditionalOnProperty(name = "app.notifications.enabled", havingValue = "true")
public class NotificationOutboxPublisher {
    private static final Logger logger = LoggerFactory.getLogger(NotificationOutboxPublisher.class);

    private final NotificationOutboxRepository outbox;
    private final KafkaTemplate<String, String> kafka;
    private final String topic;

    public NotificationOutboxPublisher(NotificationOutboxRepository outbox, KafkaTemplate<String, String> kafka,
                                       @Value("${app.notifications.topic}") String topic) {
        this.outbox = outbox;
        this.kafka = kafka;
        this.topic = topic;
    }

    @Scheduled(fixedDelayString = "${app.notifications.interval-ms}")
    public void publishPending() {
        for (var event : outbox.findTop20ByPublishedAtIsNullOrderByCreatedAtAscIdAsc()) {
            try {
                kafka.send(topic, event.getRecipientKey(), event.getPayload()).get(12, TimeUnit.SECONDS);
                outbox.markPublished(event.getId(), Instant.now());
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            } catch (ExecutionException | TimeoutException | KafkaException |
                     org.apache.kafka.common.KafkaException ex) {
                logger.warn("Will retry unpublished notification {}: {}", event.getId(), ex.toString());
                return;
            }
        }
    }
}
