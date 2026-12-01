package mx.tallernorte.api.auth;
import jakarta.validation.constraints.*;
import mx.tallernorte.api.user.UserRole;

public final class AuthDtos {
  private AuthDtos() {}
  public record RegisterRequest(@NotBlank @Size(max=120) String fullName, @NotBlank @Email @Size(max=254) String email, @NotBlank @Size(min=12, max=72) String password, @NotNull UserRole role) {}
  public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
  public record ForgotPasswordRequest(@NotBlank @Email String email) {}
  public record LoginResponse(Long id, String fullName, String email, UserRole role, Long tallerId, String accessToken) {}
  public record UserResponse(Long id, String fullName, String email, UserRole role) {}
  public record MessageResponse(String message) {}
}
