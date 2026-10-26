package app.nearbyhobbies.profile.repository;
import app.nearbyhobbies.profile.domain.UserInterest;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UserInterestRepository extends JpaRepository<UserInterest,UUID> {
 List<UserInterest> findByUserIdOrderByInterestIdAsc(UUID userId);
 long deleteByUserId(UUID userId);
}
