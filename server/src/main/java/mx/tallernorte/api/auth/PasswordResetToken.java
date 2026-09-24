package mx.tallernorte.api.auth;
import jakarta.persistence.*;
import java.time.Instant;
import mx.tallernorte.api.user.User;
@Entity
public class PasswordResetToken {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @ManyToOne(optional=false) private User user;
  @Column(nullable=false, unique=true, length=64) private String tokenHash;
  @Column(nullable=false) private Instant expiresAt;
  @Column private Instant usedAt;
  protected PasswordResetToken() {}
  public PasswordResetToken(User user, String tokenHash, Instant expiresAt) { this.user=user; this.tokenHash=tokenHash; this.expiresAt=expiresAt; }
}
