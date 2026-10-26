package app.nearbyhobbies.discovery.events;
import java.time.Instant;
import java.util.UUID;
public record IdentityLifecycleEvent(UUID eventId,String eventType,int schemaVersion,Instant occurredAt,UUID accountId,String ageBand,String status) {}
