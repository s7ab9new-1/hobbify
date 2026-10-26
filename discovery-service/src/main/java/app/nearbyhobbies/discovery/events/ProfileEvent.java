package app.nearbyhobbies.discovery.events;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
public record ProfileEvent(UUID eventId,String eventType,int schemaVersion,Instant occurredAt,UUID userId,String displayName,Boolean discoverable,List<String> interestIds) {}
