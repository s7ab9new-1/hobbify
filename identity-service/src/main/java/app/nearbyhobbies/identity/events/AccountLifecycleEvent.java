package app.nearbyhobbies.identity.events;
import app.nearbyhobbies.identity.domain.*;
import java.time.Instant;
import java.util.UUID;
public record AccountLifecycleEvent(UUID eventId,String eventType,int schemaVersion,Instant occurredAt,
 UUID accountId,AgeBand ageBand,AccountStatus status) {}
