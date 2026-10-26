package app.nearbyhobbies.profile.api;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
public record UpsertProfileRequest(@NotBlank @Size(min=2,max=40) String displayName,
 @Size(max=500) String bio,@NotNull Boolean discoverable) {}
