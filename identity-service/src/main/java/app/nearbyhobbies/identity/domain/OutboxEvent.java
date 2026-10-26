package app.nearbyhobbies.identity.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="identity_outbox_events")
public class OutboxEvent {
 @Id private UUID id;
 @Column(nullable=false,length=120) private String topic;
 @Column(name="event_key",nullable=false,length=100) private String eventKey;
 @Column(name="event_type",nullable=false,length=100) private String eventType;
 @Column(nullable=false,columnDefinition="text") private String payload;
 @Column(name="created_at",nullable=false) private Instant createdAt;
 @Column(name="published_at") private Instant publishedAt;
 protected OutboxEvent() {}
 public OutboxEvent(UUID id,String topic,String key,String type,String payload){this.id=id;this.topic=topic;eventKey=key;eventType=type;this.payload=payload;createdAt=Instant.now();}
 public UUID getId(){return id;} public String getTopic(){return topic;} public String getEventKey(){return eventKey;} public String getPayload(){return payload;}
 public void markPublished(){publishedAt=Instant.now();}
}
