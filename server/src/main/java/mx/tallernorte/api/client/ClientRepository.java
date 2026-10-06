package mx.tallernorte.api.client;
import org.springframework.data.jpa.repository.JpaRepository;
/** Repository pattern adapter for customer persistence. */
public interface ClientRepository extends JpaRepository<Client, Long> {
  boolean existsByEmailIgnoreCase(String email);
  boolean existsByWorkEmailIgnoreCase(String workEmail);
  /** Finds a duplicate work email while excluding the customer being edited. */
  boolean existsByWorkEmailIgnoreCaseAndIdNot(String workEmail, Long id);
  boolean existsByPersonalPhone(String personalPhone);
  boolean existsByWorkPhone(String workPhone);
  boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
  boolean existsByPersonalPhoneAndIdNot(String phone, Long id);
  boolean existsByWorkPhoneAndIdNot(String phone, Long id);
  org.springframework.data.domain.Page<Client> findByTallerIdAndEstatus(Long tallerId,String estatus,org.springframework.data.domain.Pageable pageable);
  org.springframework.data.domain.Page<Client> findByTallerId(Long tallerId,org.springframework.data.domain.Pageable pageable);
}
