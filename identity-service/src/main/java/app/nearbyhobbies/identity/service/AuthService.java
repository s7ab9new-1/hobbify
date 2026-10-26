package app.nearbyhobbies.identity.service;
import app.nearbyhobbies.identity.api.*;
import app.nearbyhobbies.identity.domain.*;
import app.nearbyhobbies.identity.repository.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
public class AuthService {
 private static final SecureRandom RANDOM=new SecureRandom();
 private final AccountRepository accounts; private final GuardianApprovalRepository approvals;
 private final PasswordEncoder passwords; private final JwtTokenService tokens; private final IdentityEventOutbox eventOutbox;
 private final boolean exposeGuardianToken;
 public AuthService(AccountRepository accounts,GuardianApprovalRepository approvals,PasswordEncoder passwords,
  JwtTokenService tokens,IdentityEventOutbox outbox,@Value("${app.guardian.expose-approval-token:false}") boolean exposeGuardianToken){
  this.accounts=accounts;this.approvals=approvals;this.passwords=passwords;this.tokens=tokens;this.eventOutbox=outbox;this.exposeGuardianToken=exposeGuardianToken;
 }
 @Transactional public AuthResponse signUp(SignUpRequest request){
  String email=normalize(request.email()); String guardianEmail=request.guardianEmail()==null||request.guardianEmail().isBlank()?null:normalize(request.guardianEmail());
  if(accounts.existsByEmail(email)) throw new ResponseStatusException(HttpStatus.CONFLICT,"An account with this email already exists");
  if(request.dateOfBirth().isBefore(LocalDate.of(1900,1,1))) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Date of birth is outside the supported range");
  if(request.password().getBytes(StandardCharsets.UTF_8).length>72) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password must be at most 72 UTF-8 bytes");
  AgeBand band=AgeBand.fromBirthDate(request.dateOfBirth(),LocalDate.now()); boolean needsGuardian=band.requiresGuardian();
  if(needsGuardian&&guardianEmail==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Guardian email is required for users under 18");
  if(needsGuardian&&guardianEmail.equals(email)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Guardian email must differ from the account email");
  if(!needsGuardian&&guardianEmail!=null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Guardian email is only accepted for users under 18");
  Account account=new Account(UUID.randomUUID(),email,passwords.encode(request.password()),request.dateOfBirth(),band,
    needsGuardian?AccountStatus.PENDING_GUARDIAN:AccountStatus.ACTIVE,guardianEmail);
  accounts.save(account); eventOutbox.record("AccountCreated",account);
  String invite=null;
  if(needsGuardian){invite=newToken();approvals.save(new GuardianApproval(UUID.randomUUID(),account.getId(),guardianEmail,sha256(invite),Instant.now().plusSeconds(86400)));}
  return response(account,invite);
 }
 @Transactional public AuthResponse login(LoginRequest request){
  Account account=accounts.findByEmail(normalize(request.email())).orElse(null);
  if(account==null||!passwords.matches(request.password(),account.getPasswordHash())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Email or password is incorrect");
  AgeBand currentBand=AgeBand.fromBirthDate(account.getBirthDate(),LocalDate.now());
  if(currentBand!=account.getAgeBand()){
   account.setAgeBand(currentBand);
   if(!currentBand.requiresGuardian()&&(account.getStatus()==AccountStatus.PENDING_GUARDIAN||account.getStatus()==AccountStatus.GUARDIAN_DECLINED)){
    account.setStatus(AccountStatus.ACTIVE);account.clearGuardianEmail();eventOutbox.record("AccountStatusChanged",account);
   }else{eventOutbox.record("AccountAgeBandChanged",account);}
  }
  if(account.getStatus()!=AccountStatus.ACTIVE) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Account is not active");
  return response(account,null);
 } private AuthResponse response(Account account,String guardianToken){
  if(account.getStatus()!=AccountStatus.ACTIVE) return new AuthResponse(account.getId(),account.getEmail(),account.getAgeBand(),account.getStatus(),null,null,null,exposeGuardianToken?guardianToken:null);
  JwtTokenService.IssuedToken token=tokens.issue(account);
  return new AuthResponse(account.getId(),account.getEmail(),account.getAgeBand(),account.getStatus(),token.value(),"Bearer",token.expiresAt(),null);
 }
 static String normalize(String value){return value.trim().toLowerCase(Locale.ROOT);}
 static String newToken(){byte[] bytes=new byte[32];RANDOM.nextBytes(bytes);return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);}
 static String sha256(String value){try{return java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
}


