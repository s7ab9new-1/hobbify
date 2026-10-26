package app.nearbyhobbies.identity.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="guardian_approvals")
public class GuardianApproval {
 @Id private UUID id;
 @Column(name="account_id",nullable=false) private UUID accountId;
 @Column(name="guardian_email",nullable=false,length=320) private String guardianEmail;
 @Column(name="token_hash",nullable=false,unique=true,length=64) private String tokenHash;
 @Column(name="expires_at",nullable=false) private Instant expiresAt;
 @Column(name="decided_at") private Instant decidedAt;
 @Column(name="consent_granted") private Boolean consentGranted;
 protected GuardianApproval() {}
 public GuardianApproval(UUID id,UUID accountId,String email,String tokenHash,Instant expiresAt){this.id=id;this.accountId=accountId;this.guardianEmail=email;this.tokenHash=tokenHash;this.expiresAt=expiresAt;}
 public UUID getAccountId(){return accountId;} public String getGuardianEmail(){return guardianEmail;} public Instant getDecidedAt(){return decidedAt;}
 public boolean isExpired(Instant now){return expiresAt.isBefore(now);} public void decide(boolean granted){decidedAt=Instant.now();consentGranted=granted;}
}
