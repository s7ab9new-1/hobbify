package app.nearbyhobbies.discovery.domain;
import jakarta.persistence.*;
import java.util.UUID;
@Entity @Table(name="discovery_interests",uniqueConstraints=@UniqueConstraint(name="uq_discovery_user_interest",columnNames={"user_id","interest_id"}))
public class DiscoveryInterest {
 @Id private UUID id;
 @Column(name="user_id",nullable=false) private UUID userId;
 @Column(name="interest_id",nullable=false,length=60) private String interestId;
 protected DiscoveryInterest() {}
 public DiscoveryInterest(UUID id,UUID userId,String interestId){this.id=id;this.userId=userId;this.interestId=interestId;}
 public UUID getUserId(){return userId;} public String getInterestId(){return interestId;}
}
