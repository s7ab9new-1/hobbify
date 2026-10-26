package app.nearbyhobbies.identity.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
@Entity @Table(name="identity_accounts")
public class Account {
 @Id private UUID id;
 @Column(name="email_address",nullable=false,unique=true,length=320) private String email;
 @Column(name="password_hash",nullable=false,length=100) private String passwordHash;
 @Column(name="birth_date",nullable=false) private LocalDate birthDate;
 @Enumerated(EnumType.STRING) @Column(name="age_band",nullable=false,length=16) private AgeBand ageBand;
 @Enumerated(EnumType.STRING) @Column(name="account_status",nullable=false,length=32) private AccountStatus status;
 @Column(name="guardian_email",length=320) private String guardianEmail;
 @Column(name="created_at",nullable=false) private Instant createdAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 protected Account() {}
 public Account(UUID id,String email,String passwordHash,LocalDate birthDate,AgeBand ageBand,AccountStatus status,String guardianEmail) {
  this.id=id; this.email=email; this.passwordHash=passwordHash; this.birthDate=birthDate; this.ageBand=ageBand; this.status=status; this.guardianEmail=guardianEmail;
 }
 @PrePersist void onCreate(){createdAt=Instant.now();updatedAt=createdAt;}
 @PreUpdate void onUpdate(){updatedAt=Instant.now();}
 public UUID getId(){return id;} public String getEmail(){return email;} public String getPasswordHash(){return passwordHash;}
 public LocalDate getBirthDate(){return birthDate;} public AgeBand getAgeBand(){return ageBand;} public AccountStatus getStatus(){return status;}
 public String getGuardianEmail(){return guardianEmail;} public void setStatus(AccountStatus s){status=s;} public void setAgeBand(AgeBand b){ageBand=b;} public void clearGuardianEmail(){guardianEmail=null;}
}

