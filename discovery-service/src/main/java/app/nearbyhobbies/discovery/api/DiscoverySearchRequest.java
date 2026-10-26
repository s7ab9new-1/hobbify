package app.nearbyhobbies.discovery.api;
import jakarta.validation.constraints.*;
import java.util.List;
public record DiscoverySearchRequest(@NotNull @Size(min=1,max=30) List<@NotBlank @Size(max=60) String> interestIds) {}
