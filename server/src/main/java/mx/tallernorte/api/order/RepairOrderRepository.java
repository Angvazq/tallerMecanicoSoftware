package mx.tallernorte.api.order;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

/** Persistencia de órdenes vigentes con lectura completa y bloqueo para transiciones. */
public interface RepairOrderRepository extends JpaRepository<RepairOrder, Long> {
    @EntityGraph(attributePaths = {"client", "vehicle", "abiertoPor", "responsable"})
    Optional<RepairOrder> findByIdAndDeletedAtIsNull(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from RepairOrder o join fetch o.client join fetch o.vehicle "
        + "join fetch o.abiertoPor left join fetch o.responsable "
        + "where o.id=:id and o.deletedAt is null")
    Optional<RepairOrder> findForUpdate(@Param("id") Long id);
}
