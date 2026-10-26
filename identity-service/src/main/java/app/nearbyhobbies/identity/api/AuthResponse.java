package app.nearbyhobbies.identity.api;
import app.nearbyhobbies.identity.domain.*;
import java.time.Instant;
import java.util.UUID;
public record AuthResponse(UUID userId,String email,AgeBand ageBand,AccountStatus status,
 String accessToken,String tokenType,Instant expiresAt,String guardianApprovalToken) {}
