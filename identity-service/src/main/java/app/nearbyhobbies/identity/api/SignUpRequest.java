package app.nearbyhobbies.identity.api;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public record SignUpRequest(@NotBlank @Email @Size(max=320) String email,
 @NotBlank @Size(min=12,max=72) String password,
 @NotNull @Past LocalDate dateOfBirth,
 @Email @Size(max=320) String guardianEmail) {}
