package mx.tallernorte.api.status;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
/** Repositorio que expone exclusivamente estados no eliminados. */
public interface StatusRepository extends JpaRepository<StatusCatalog,Long> {
  Optional<StatusCatalog> findByIdAndDeletedAtIsNull(Long id);
  Optional<StatusCatalog> findByNombreIgnoreCaseAndDeletedAtIsNull(String nombre);
  boolean existsByNombreIgnoreCaseAndDeletedAtIsNull(String nombre);
  boolean existsByNombreIgnoreCaseAndIdNotAndDeletedAtIsNull(String nombre,Long id);
  Page<StatusCatalog> findByDeletedAtIsNull(Pageable pageable);
  List<StatusCatalog> findByDeletedAtIsNullOrderByNombreAsc();
}
