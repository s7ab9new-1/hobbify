package app.nearbyhobbies.identity.api;
import app.nearbyhobbies.identity.domain.Account;
import app.nearbyhobbies.identity.repository.AccountRepository;
import app.nearbyhobbies.identity.service.AuthService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/v1")
public class AuthController {
 private final AuthService auth; private final AccountRepository accounts;
 public AuthController(AuthService auth,AccountRepository accounts){this.auth=auth;this.accounts=accounts;}
 @PostMapping("/auth/sign-up") @ResponseStatus(HttpStatus.CREATED) public AuthResponse signUp(@Valid @RequestBody SignUpRequest request){return auth.signUp(request);}
 @PostMapping("/auth/login") public AuthResponse login(@Valid @RequestBody LoginRequest request){return auth.login(request);}
 @GetMapping("/me") public AccountView me(@AuthenticationPrincipal Jwt jwt){
  Account account=accounts.findById(UUID.fromString(jwt.getSubject())).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
  return AccountView.from(account);
 }
}
