package app.nearbyhobbies.discovery.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="discovery_profiles")
public class DiscoveryProfile {
 @Id @Column(name="user_id",nullable=false) private UUID userId;
 @Enumerated(EnumType.STRING) @Column(name="age_band",length=20) private AgeBand ageBand;
 @Enumerated(EnumType.STRING) @Column(name="account_status",length=30) private AccountStatus accountStatus;
 @Column(name="display_name",length=40) private String displayName;
 @Column(nullable=false) private boolean discoverable;
 private Double latitude; private Double longitude;
 @Column(name="preferred_radius_km") private Double preferredRadiusKm;
 @Column(name="location_updated_at") private Instant locationUpdatedAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 protected DiscoveryProfile() {}
 public DiscoveryProfile(UUID userId){this.userId=userId;this.updatedAt=Instant.now();}
 @PrePersist @PreUpdate void touch(){updatedAt=Instant.now();}
 public void syncIdentity(AgeBand ageBand,AccountStatus status){this.ageBand=ageBand;this.accountStatus=status;}
 public void syncProfile(String name,Boolean discoverable){if(name!=null)this.displayName=name;if(discoverable!=null)this.discoverable=discoverable;}
 public void updateSettings(double latitude,double longitude,double radiusKm){this.latitude=latitude;this.longitude=longitude;this.preferredRadiusKm=radiusKm;this.locationUpdatedAt=Instant.now();}
 public UUID getUserId(){return userId;} public AgeBand getAgeBand(){return ageBand;} public AccountStatus getAccountStatus(){return accountStatus;}
 public String getDisplayName(){return displayName;} public boolean isDiscoverable(){return discoverable;} public Double getLatitude(){return latitude;}
 public Double getLongitude(){return longitude;} public Double getPreferredRadiusKm(){return preferredRadiusKm;}
}
