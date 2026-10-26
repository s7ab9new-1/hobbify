package app.nearbyhobbies.profile.api;
import app.nearbyhobbies.profile.service.InterestService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController
public class InterestController {
 private final InterestService service;
 public InterestController(InterestService service){this.service=service;}
 @GetMapping("/api/v1/interests") public List<InterestView> catalog(){return service.catalog();}
 @GetMapping("/api/v1/me/interests") public MyInterestsView mine(@AuthenticationPrincipal Jwt jwt){return service.mine(UUID.fromString(jwt.getSubject()));}
 @PutMapping("/api/v1/me/interests") public MyInterestsView replace(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody UpdateInterestsRequest request){return service.replace(UUID.fromString(jwt.getSubject()),request);}
}
