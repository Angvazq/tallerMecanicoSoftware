package mx.tallernorte.api.user;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "users")
public class User {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(nullable = false, length = 120) private String fullName;
  @Column(nullable = false, length = 254) private String email;
  @Column(nullable = false, length = 100) private String passwordHash;
  @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private UserRole role;
  @Column(name="taller_id") private Long tallerId;
  @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();
  @Column(name="deleted_at") private Instant deletedAt;
  @Column(name="deleted_by") private Long deletedBy;
  protected User() {}
  public User(String fullName, String email, String passwordHash, UserRole role) { this.fullName=fullName; this.email=email; this.passwordHash=passwordHash; this.role=role; }
  public Long getId() { return id; } public String getFullName() { return fullName; } public String getEmail() { return email; } public String getPasswordHash() { return passwordHash; } public UserRole getRole() { return role; } public Long getTallerId() { return tallerId; }
}
