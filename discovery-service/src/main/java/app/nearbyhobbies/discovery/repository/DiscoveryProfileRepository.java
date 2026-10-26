package app.nearbyhobbies.discovery.repository;
import app.nearbyhobbies.discovery.domain.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface DiscoveryProfileRepository extends JpaRepository<DiscoveryProfile,UUID> {
 @Query("select p from DiscoveryProfile p where p.userId <> :userId and p.ageBand=:ageBand and p.accountStatus=:status and p.discoverable=true and p.latitude is not null and p.longitude is not null")
 List<DiscoveryProfile> findEligibleCandidates(@Param("userId") UUID userId,@Param("ageBand") AgeBand ageBand,@Param("status") AccountStatus status);
}
