package app.nearbyhobbies.discovery.api;
import java.util.List;
import java.util.UUID;
public record PersonCard(UUID userId,String displayName,List<String> sharedInterests,String approximateDistance) {}
