package app.nearbyhobbies.profile.api;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
public record UpdateInterestsRequest(@NotNull @Size(max=30) List<@NotBlank @Size(max=60) String> interestIds) {}
