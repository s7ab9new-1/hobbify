package app.nearbyhobbies.discovery.repository;
import app.nearbyhobbies.discovery.domain.DiscoveryInterest;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DiscoveryInterestRepository extends JpaRepository<DiscoveryInterest,UUID> {
 List<DiscoveryInterest> findByUserIdInAndInterestIdIn(Collection<UUID> userIds,Collection<String> interestIds);
 void deleteAllByUserId(UUID userId);
}
