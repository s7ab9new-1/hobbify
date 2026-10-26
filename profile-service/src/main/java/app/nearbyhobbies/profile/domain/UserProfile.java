package app.nearbyhobbies.profile.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="user_profiles")
public class UserProfile {
 @Id @Column(name="user_id",nullable=false) private UUID userId;
 @Column(name="display_name",nullable=false,length=40) private String displayName;
 @Column(name="bio",length=500) private String bio;
 @Column(name="discoverable",nullable=false) private boolean discoverable;
 @Column(name="created_at",nullable=false) private Instant createdAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 protected UserProfile() {}
 public UserProfile(UUID userId,String displayName,String bio,boolean discoverable){this.userId=userId;this.displayName=displayName;this.bio=bio;this.discoverable=discoverable;}
 @PrePersist void create(){createdAt=Instant.now();updatedAt=createdAt;}
 @PreUpdate void update(){updatedAt=Instant.now();}
 public UUID getUserId(){return userId;} public String getDisplayName(){return displayName;} public String getBio(){return bio;}
 public boolean isDiscoverable(){return discoverable;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
 public void update(String name,String bio,boolean discoverable){this.displayName=name;this.bio=bio;this.discoverable=discoverable;}
}
