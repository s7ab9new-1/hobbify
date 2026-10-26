package app.nearbyhobbies.profile.api;
import app.nearbyhobbies.profile.service.ProfileService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/me/profile")
public class ProfileController {
 private final ProfileService service;
 public ProfileController(ProfileService service){this.service=service;}
 @GetMapping public ProfileView get(@AuthenticationPrincipal Jwt jwt){return service.get(UUID.fromString(jwt.getSubject()));}
 @PutMapping public ProfileView upsert(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody UpsertProfileRequest request){return service.upsert(UUID.fromString(jwt.getSubject()),request);}
}
