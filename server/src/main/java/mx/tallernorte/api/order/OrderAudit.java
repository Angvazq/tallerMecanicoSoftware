package mx.tallernorte.api.order;

import jakarta.persistence.*;
import java.time.Instant;
import mx.tallernorte.api.user.User;

/** Evento inmutable que permite reconstruir las acciones sobre una orden. */
@Entity
@Table(name = "ordenes_auditoria")
public class OrderAudit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "orden_id") private RepairOrder order;
    @Column(nullable = false, length = 40) private String accion;
    @Column(nullable = false, length = 2000) private String detalle;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "usuario_id") private User user;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt = Instant.now();

    protected OrderAudit() {}

    /** Crea un evento de negocio sin almacenar credenciales ni contenido binario. */
    public OrderAudit(RepairOrder order, String action, String detail, User user) {
        this.order = order;
        this.accion = action;
        this.detalle = detail;
        this.user = user;
    }
}
