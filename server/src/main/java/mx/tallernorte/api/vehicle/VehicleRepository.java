package mx.tallernorte.api.vehicle;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Repositorio de vehículos no eliminados para validaciones de negocio. */
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    boolean existsByStatusIdAndDeletedAtIsNull(Long id);
    boolean existsByNumeroSerieAndDeletedAtIsNull(String vin);
    boolean existsByPlacaAndDeletedAtIsNull(String plate);
    Optional<Vehicle> findByIdAndDeletedAtIsNull(Long id);
    Optional<Vehicle> findFirstByNumeroSerieAndDeletedAtIsNullOrPlacaAndDeletedAtIsNull(String vin, String plate);

    /** Bloquea el registro durante edición o desactivación para evitar actualizaciones concurrentes. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Vehicle v where v.id = :id")
    Optional<Vehicle> findForUpdate(@Param("id") Long id);

    /** Localiza un VIN o placa activos usados por otro vehículo. */
    @Query("select v from Vehicle v where v.deletedAt is null and v.id <> :id and (v.numeroSerie = :vin or v.placa = :placa)")
    Optional<Vehicle> findDuplicateExcluding(
        @Param("id") Long id,
        @Param("vin") String vin,
        @Param("placa") String placa);
}
