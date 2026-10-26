package app.nearbyhobbies.profile.repository;
import app.nearbyhobbies.profile.domain.Hobby;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface HobbyRepository extends JpaRepository<Hobby,String> {
 List<Hobby> findByActiveTrueOrderByCategoryAscNameAsc();
 List<Hobby> findByIdInAndActiveTrue(Collection<String> ids);
}
