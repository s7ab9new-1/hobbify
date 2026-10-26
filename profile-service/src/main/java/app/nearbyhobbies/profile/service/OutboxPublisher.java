package app.nearbyhobbies.profile.service;
import app.nearbyhobbies.profile.domain.OutboxEvent;
import app.nearbyhobbies.profile.repository.OutboxEventRepository;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
@Component
public class OutboxPublisher {
 private static final Logger log=LoggerFactory.getLogger(OutboxPublisher.class);
 private final OutboxEventRepository events;private final KafkaTemplate<String,String> kafka;
 public OutboxPublisher(OutboxEventRepository events,KafkaTemplate<String,String> kafka){this.events=events;this.kafka=kafka;}
 @Scheduled(fixedDelayString="${app.outbox.poll-interval-ms:1000}") @Transactional
 public void publishPending(){List<OutboxEvent> pending=events.findTop100ByPublishedAtIsNullOrderByCreatedAtAsc();for(OutboxEvent e:pending){try{kafka.send(e.getTopic(),e.getEventKey(),e.getPayload()).get(5,TimeUnit.SECONDS);e.markPublished();}catch(Exception ex){log.warn("Profile outbox event {} will be retried",e.getId());break;}}}
}
