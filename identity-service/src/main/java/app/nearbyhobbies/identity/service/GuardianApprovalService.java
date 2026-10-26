package app.nearbyhobbies.identity.service;
import app.nearbyhobbies.identity.api.*;
import app.nearbyhobbies.identity.domain.*;
import app.nearbyhobbies.identity.repository.*;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
public class GuardianApprovalService {
 private final GuardianApprovalRepository approvals; private final AccountRepository accounts; private final IdentityEventOutbox eventOutbox;
 public GuardianApprovalService(GuardianApprovalRepository approvals,AccountRepository accounts,IdentityEventOutbox eventOutbox){this.approvals=approvals;this.accounts=accounts;this.eventOutbox=eventOutbox;}
 @Transactional public AccountView decide(GuardianDecisionRequest request){
  String email=AuthService.normalize(request.guardianEmail());
  GuardianApproval approval=approvals.findByTokenHash(AuthService.sha256(request.approvalToken())).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Approval link is invalid"));
  if(approval.getDecidedAt()!=null||approval.isExpired(Instant.now())) throw new ResponseStatusException(HttpStatus.GONE,"Approval link is expired or already used");
  if(!approval.getGuardianEmail().equals(email)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Guardian email does not match the invitation");
  Account account=accounts.findById(approval.getAccountId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Account not found"));
  if(account.getStatus()!=AccountStatus.PENDING_GUARDIAN) throw new ResponseStatusException(HttpStatus.CONFLICT,"Account is not awaiting guardian approval");
  boolean granted=request.consentGranted(); approval.decide(granted);
  account.setStatus(granted?AccountStatus.ACTIVE:AccountStatus.GUARDIAN_DECLINED);
  eventOutbox.record("AccountStatusChanged",account); return AccountView.from(account);
 }
}
