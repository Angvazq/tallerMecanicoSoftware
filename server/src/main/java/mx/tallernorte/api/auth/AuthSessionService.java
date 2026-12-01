package mx.tallernorte.api.auth;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import mx.tallernorte.api.user.User;
import mx.tallernorte.api.user.UserRepository;
import mx.tallernorte.api.user.UserRole;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Maintains short-lived, opaque access tokens and verifies roles on every protected request. */
@Service
public class AuthSessionService {
  private record Session(Long userId, Instant expiresAt) {}
  private final Map<String, Session> sessions = new ConcurrentHashMap<>();
  private final UserRepository users;

  /** Receives the user repository used to re-check roles on protected operations. */
  public AuthSessionService(UserRepository users) { this.users = users; }

  /** Creates a cryptographically random session token valid for eight hours. */
  public String createSession(User user) {
    byte[] bytes = new byte[32]; new SecureRandom().nextBytes(bytes);
    String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    sessions.put(token, new Session(user.getId(), Instant.now().plus(8, ChronoUnit.HOURS)));
    return token;
  }

  /** Resolves a bearer token and confirms the current database role is authorized. */
  public User requireClientRegistrationAccess(String authorization) {
    return requireRoles(authorization, Set.of(UserRole.ADMINISTRADOR, UserRole.RECEPCIONISTA));
  }

  /** Resuelve la sesión y exige uno de los roles indicados usando el rol vigente en base de datos. */
  public User requireRoles(String authorization, Set<UserRole> allowedRoles) {
    if (authorization == null || !authorization.startsWith("Bearer ")) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Autenticación requerida.");
    Session session = sessions.get(authorization.substring(7));
    if (session == null || session.expiresAt().isBefore(Instant.now())) {
      if (session != null) sessions.remove(authorization.substring(7));
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión no válida o expirada.");
    }
    User user = users.findByIdAndDeletedAtIsNull(session.userId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no disponible."));
    if (!allowedRoles.contains(user.getRole())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes autorización para realizar esta operación.");
    return user;
  }
}
