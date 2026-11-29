package com.gallery.event;

import com.gallery.common.dto.GalleryEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(GalleryEvent event) {
        try {
            rabbitTemplate.convertAndSend(GalleryEvent.EXCHANGE, event.type(), event);
            log.info("Published {} ({})", event.type(), event.eventId());
        } catch (AmqpException e) {
            log.error("Failed to publish {} ({}): {}", event.type(), event.eventId(), e.getMessage());
        }
    }
}
