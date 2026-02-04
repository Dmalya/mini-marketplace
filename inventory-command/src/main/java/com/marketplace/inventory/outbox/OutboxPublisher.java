package com.marketplace.inventory.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisher {


    private final OutboxEventRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    private static final String TOPIC = "inventory-events";

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void publish() {
        List<OutboxEvent> events =
                repository.findTop10ByPublishedFalseOrderByCreatedAt();

        if (events.isEmpty()) return;

        log.info("Publishing {} outbox events", events.size());

        for (OutboxEvent event : events) {
            kafkaTemplate.send(
                    TOPIC,
                    event.getAggregateId().toString(),
                    event.getPayload()
            );
            event.markPublished();
            repository.save(event);

            log.info("Published event {} for aggregate {}",
                    event.getEventType(), event.getAggregateId());
        }
    }
}
