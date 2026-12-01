package mx.tallernorte.api.user;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a identidades habilitadas y al contexto de taller de cada empleado. */
public interface UserRepository extends JpaRepository<User, Long> {
  Optional<User> findByIdAndDeletedAtIsNull(Long id);
  Optional<User> findByEmailAndDeletedAtIsNull(String email);
  Optional<User> findByIdAndTallerIdAndRoleAndDeletedAtIsNull(Long id, Long tallerId, UserRole role);
  List<User> findByTallerIdAndRoleAndDeletedAtIsNullOrderByFullNameAsc(Long tallerId, UserRole role);
  boolean existsByEmailAndDeletedAtIsNull(String email);
}
