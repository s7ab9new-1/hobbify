package app.nearbyhobbies.identity.repository;
import app.nearbyhobbies.identity.domain.GuardianApproval;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
public interface GuardianApprovalRepository extends JpaRepository<GuardianApproval,UUID> {
 Optional<GuardianApproval> findByTokenHash(String tokenHash);
}
