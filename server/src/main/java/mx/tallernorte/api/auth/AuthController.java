package mx.tallernorte.api.auth;

import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import mx.tallernorte.api.auth.AuthDtos.*;
import mx.tallernorte.api.user.*;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth")
public class AuthController {
  private final UserRepository users; private final PasswordResetTokenRepository resetTokens; private final PasswordEncoder passwords; private final AuthSessionService sessions;
  public AuthController(UserRepository users, PasswordResetTokenRepository resetTokens, PasswordEncoder passwords, AuthSessionService sessions) { this.users=users; this.resetTokens=resetTokens; this.passwords=passwords; this.sessions=sessions; }
  @PostMapping("/register") public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest body) {
    var email = body.email().trim().toLowerCase();
    if (users.existsByEmailAndDeletedAtIsNull(email)) return ResponseEntity.status(HttpStatus.CONFLICT).body(new MessageResponse("No fue posible crear la cuenta."));
    var user = users.save(new User(body.fullName().trim(), email, passwords.encode(body.password()), body.role()));
    return ResponseEntity.status(HttpStatus.CREATED).body(new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole()));
  }
  /** Authenticates a user and returns an opaque token for protected API requests. */
  @PostMapping("/login") public ResponseEntity<?> login(@Valid @RequestBody LoginRequest body) {
    var user=users.findByEmailAndDeletedAtIsNull(body.email().trim().toLowerCase());
    if (user.isEmpty() || !passwords.matches(body.password(), user.get().getPasswordHash())) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MessageResponse("Correo o contraseña incorrectos."));
    var u=user.get(); return ResponseEntity.ok(new LoginResponse(u.getId(),u.getFullName(),u.getEmail(),u.getRole(),u.getTallerId(),sessions.createSession(u)));
  }
  @PostMapping("/forgot-password") public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest body) throws Exception {
    var user = users.findByEmailAndDeletedAtIsNull(body.email().trim().toLowerCase());
    if (user.isPresent()) { byte[] bytes=new byte[32]; new SecureRandom().nextBytes(bytes); String raw=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes); String hash=Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8))); resetTokens.save(new PasswordResetToken(user.get(), hash, Instant.now().plus(30, ChronoUnit.MINUTES))); /* Send raw token using configured mail provider; never return it in the API. */ }
    return new MessageResponse("Si existe una cuenta, recibirás instrucciones para restablecer tu contraseña.");
  }
}
