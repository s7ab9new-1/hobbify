package app.nearbyhobbies.discovery.api;
import app.nearbyhobbies.discovery.domain.AgeBand;
import app.nearbyhobbies.discovery.service.DiscoveryService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController
public class DiscoveryController {
 private final DiscoveryService service;
 public DiscoveryController(DiscoveryService service){this.service=service;}
 @PutMapping("/api/v1/me/discovery-settings") public DiscoverySettingsResponse settings(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody DiscoverySettingsRequest request){return service.saveSettings(userId(jwt),ageBand(jwt),request);}
 @PostMapping("/api/v1/discovery/search") public DiscoverySearchResponse search(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody DiscoverySearchRequest request){return service.search(userId(jwt),ageBand(jwt),request);}
 private static UUID userId(Jwt jwt){return UUID.fromString(jwt.getSubject());}
 private static AgeBand ageBand(Jwt jwt){try{return AgeBand.valueOf(jwt.getClaimAsString("age_band"));}catch(Exception ex){throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Access token has no valid age band");}}
}
