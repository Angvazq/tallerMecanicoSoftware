package mx.tallernorte.api.vehicle;

import org.springframework.data.jpa.repository.JpaRepository;

/** Persiste el historial inmutable de actualizaciones y desactivaciones de vehículos. */
public interface VehicleAuditRepository extends JpaRepository<VehicleAudit, Long> {}
