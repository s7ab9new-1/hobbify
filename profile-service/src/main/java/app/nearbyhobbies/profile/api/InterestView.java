package app.nearbyhobbies.profile.api;
import app.nearbyhobbies.profile.domain.Hobby;
public record InterestView(String id,String name,String category) {
 public static InterestView from(Hobby h){return new InterestView(h.getId(),h.getName(),h.getCategory());}
}
