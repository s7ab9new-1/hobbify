package app.nearbyhobbies.identity.api;
import app.nearbyhobbies.identity.service.GuardianApprovalService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/guardian")
public class GuardianController {
 private final GuardianApprovalService service;
 public GuardianController(GuardianApprovalService service){this.service=service;}
 @PostMapping("/approval/decision") public AccountView decide(@Valid @RequestBody GuardianDecisionRequest request){return service.decide(request);}
}
