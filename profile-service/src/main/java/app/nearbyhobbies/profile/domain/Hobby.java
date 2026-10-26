package app.nearbyhobbies.profile.domain;
import jakarta.persistence.*;
@Entity @Table(name="hobbies")
public class Hobby {
 @Id @Column(name="interest_id",length=60) private String id;
 @Column(nullable=false,length=80) private String name;
 @Column(nullable=false,length=40) private String category;
 @Column(nullable=false) private boolean active;
 protected Hobby() {}
 public String getId(){return id;} public String getName(){return name;} public String getCategory(){return category;} public boolean isActive(){return active;}
}
