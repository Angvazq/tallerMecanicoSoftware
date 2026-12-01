package mx.tallernorte.api.vehicle;

import jakarta.persistence.*;
import java.time.Instant;

/** Versión inmutable de una ficha de vehículo antes y después de una operación administrativa. */
@Entity
@Table(name = "vehiculo_auditoria")
public class VehicleAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehiculo_id")
    private Vehicle vehicle;
    @Column(nullable = false, length = 20)
    private String accion;
    @Lob
    @Column(name = "datos_anteriores", nullable = false, columnDefinition = "LONGTEXT")
    private String datosAnteriores;
    @Lob
    @Column(name = "datos_nuevos", columnDefinition = "LONGTEXT")
    private String datosNuevos;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected VehicleAudit() {}

    /** Registra quién realizó la acción y las versiones que permiten reconstruir el historial. */
    public VehicleAudit(Vehicle vehicle, String accion, String anteriores, String nuevos, Long usuarioId) {
        this.vehicle = vehicle;
        this.accion = accion;
        this.datosAnteriores = anteriores;
        this.datosNuevos = nuevos;
        this.usuarioId = usuarioId;
    }
}
