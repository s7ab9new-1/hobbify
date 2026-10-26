package app.nearbyhobbies.profile.api;
import app.nearbyhobbies.profile.domain.UserProfile;
import java.time.Instant;
import java.util.UUID;
public record ProfileView(UUID userId,String displayName,String bio,boolean discoverable,Instant createdAt,Instant updatedAt) {
 public static ProfileView from(UserProfile p){return new ProfileView(p.getUserId(),p.getDisplayName(),p.getBio(),p.isDiscoverable(),p.getCreatedAt(),p.getUpdatedAt());}
}
