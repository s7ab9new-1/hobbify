package app.nearbyhobbies.discovery.api;
import java.util.List;
public record DiscoverySearchResponse(double radiusKm,int resultCount,List<PersonCard> people) {}
