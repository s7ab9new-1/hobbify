package app.nearbyhobbies.identity.api;
import app.nearbyhobbies.identity.domain.*;
import java.util.UUID;
public record AccountView(UUID userId,String email,AgeBand ageBand,AccountStatus status) {
 public static AccountView from(Account a){return new AccountView(a.getId(),a.getEmail(),a.getAgeBand(),a.getStatus());}
}
