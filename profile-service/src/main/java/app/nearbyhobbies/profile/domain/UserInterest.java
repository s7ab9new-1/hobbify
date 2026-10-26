package app.nearbyhobbies.profile.domain;
import jakarta.persistence.*;
import java.util.UUID;
@Entity @Table(name="user_interests",uniqueConstraints=@UniqueConstraint(name="uq_user_interest",columnNames={"user_id","interest_id"}))
public class UserInterest {
 @Id private UUID id;
 @Column(name="user_id",nullable=false) private UUID userId;
 @Column(name="interest_id",nullable=false,length=60) private String interestId;
 protected UserInterest() {}
 public UserInterest(UUID id,UUID userId,String interestId){this.id=id;this.userId=userId;this.interestId=interestId;}
 public UUID getUserId(){return userId;} public String getInterestId(){return interestId;}
}
