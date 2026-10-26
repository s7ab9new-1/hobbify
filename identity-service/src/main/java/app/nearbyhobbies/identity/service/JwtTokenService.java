package app.nearbyhobbies.identity.service;
import app.nearbyhobbies.identity.domain.Account;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
@Service
public class JwtTokenService {
 private final JwtEncoder encoder; private final long ttlMinutes;
 public JwtTokenService(@Value("${app.jwt.secret-base64}") String secret,@Value("${app.jwt.ttl-minutes:15}") long ttlMinutes){
  byte[] bytes=Base64.getDecoder().decode(secret); if(bytes.length<32) throw new IllegalArgumentException("JWT key must be at least 256 bits");
  SecretKey key=new SecretKeySpec(bytes,"HmacSHA256"); this.encoder=new NimbusJwtEncoder(new ImmutableSecret<>(key)); this.ttlMinutes=ttlMinutes;
 }
 public IssuedToken issue(Account account){
  Instant now=Instant.now(), expires=now.plus(ttlMinutes,ChronoUnit.MINUTES);
  JwtClaimsSet claims=JwtClaimsSet.builder().issuer("nearby-hobbies-identity").issuedAt(now).expiresAt(expires)
   .subject(account.getId().toString()).audience(java.util.List.of("nearby-hobbies-api")).claim("age_band",account.getAgeBand().name()).build();
  JwsHeader header=JwsHeader.with(MacAlgorithm.HS256).build();
  return new IssuedToken(encoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue(),expires);
 }
 public record IssuedToken(String value,Instant expiresAt) {}
}


