package mx.tallernorte.api.client;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
/** Defines validated form fields sent as multipart data when creating a client. */
public record ClientCreateRequest(
  @NotBlank @Size(max=120) String fullName, @NotBlank @Size(max=120) String alternateContactName,
  @NotNull @Min(0) @Max(130) Integer age, @NotNull @Past LocalDate birthDate,
  @NotBlank @Pattern(regexp="^[0-9+() -]{7,20}$") String personalPhone, @NotBlank @Pattern(regexp="^[0-9+() -]{7,20}$") String workPhone,
  @NotBlank @Email @Size(max=254) String email, @Email @Size(max=254) String workEmail,
  @NotBlank @Size(max=100) String photoContentType, @NotBlank @Size(max=255) String street,
  @NotBlank @Size(max=120) String neighborhood, @NotBlank @Size(max=120) String municipality,
  @NotBlank @Size(max=120) String state, @NotBlank @Pattern(regexp="^[0-9]{5}$") String postalCode, @NotNull Long tallerId) {}
