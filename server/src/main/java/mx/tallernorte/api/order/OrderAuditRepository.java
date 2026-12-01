package mx.tallernorte.api.order;

import org.springframework.data.jpa.repository.JpaRepository;

/** Guarda eventos de auditoría de las órdenes de reparación. */
public interface OrderAuditRepository extends JpaRepository<OrderAudit, Long> {}
