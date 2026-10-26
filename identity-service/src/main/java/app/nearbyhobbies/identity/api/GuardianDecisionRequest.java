package app.nearbyhobbies.identity.api;
import jakarta.validation.constraints.*;
public record GuardianDecisionRequest(@NotBlank @Size(min=32,max=128) String approvalToken,
 @NotBlank @Email @Size(max=320) String guardianEmail,@NotNull Boolean consentGranted) {}
