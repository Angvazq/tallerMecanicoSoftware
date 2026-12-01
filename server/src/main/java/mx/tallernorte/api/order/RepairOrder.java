package mx.tallernorte.api.order;

import jakarta.persistence.*;
import java.time.Instant;
import mx.tallernorte.api.client.Client;
import mx.tallernorte.api.user.User;
import mx.tallernorte.api.vehicle.Vehicle;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Orden que preserva la recepción y el traspaso interno de un vehículo. */
@Entity
@Table(name = "ordenes_reparacion")
public class RepairOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 32) private String folio;
    @Column(name = "taller_id", nullable = false) private Long tallerId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "cliente_id") private Client client;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "vehiculo_id") private Vehicle vehicle;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private RepairOrderStatus estado;
    @Column(name = "kilometraje_ingreso", nullable = false) private Long kilometrajeIngreso;
    @Enumerated(EnumType.STRING) @Column(name = "nivel_combustible", nullable = false, length = 20) private FuelLevel nivelCombustible;
    @Column(name = "motivo_ingreso", nullable = false, length = 1000) private String motivoIngreso;
    @Column(name = "condiciones_ingreso", nullable = false, length = 2000) private String condicionesIngreso;
    @Lob @JdbcTypeCode(SqlTypes.LONGVARBINARY) private byte[] evidencia;
    @Column(name = "evidencia_tipo", length = 100) private String evidenciaTipo;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "abierto_por") private User abiertoPor;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "responsable_id") private User responsable;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "entregado_diagnostico_por") private User entregadoDiagnosticoPor;
    @Column(name = "entregado_diagnostico_at") private Instant entregadoDiagnosticoAt;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "cancelado_por") private User canceladoPor;
    @Column(name = "cancelado_at") private Instant canceladoAt;
    @Column(name = "motivo_cancelacion", length = 500) private String motivoCancelacion;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false) private Instant updatedAt = Instant.now();
    @Column(name = "deleted_at") private Instant deletedAt;
    @Column(name = "deleted_by") private Long deletedBy;

    protected RepairOrder() {}

    /** Abre una orden en recepción con asociaciones ya validadas por el servicio. */
    public RepairOrder(String folio, Long tallerId, Client client, Vehicle vehicle,
                       User abiertoPor, OrderReceptionRequest request, byte[] evidence, String evidenceType) {
        this.folio = folio;
        this.tallerId = tallerId;
        this.client = client;
        this.vehicle = vehicle;
        this.abiertoPor = abiertoPor;
        this.estado = RepairOrderStatus.RECEPCION;
        applyReception(request, evidence, evidenceType);
    }

    /** Corrige únicamente la información mutable de ingreso y conserva asociaciones y estado. */
    public void correctReception(OrderReceptionRequest request, byte[] evidence, String evidenceType) {
        applyReception(request, evidence, evidenceType);
    }

    /** Asigna al Mecánico confirmado y deja la orden lista para el traspaso interno. */
    public void assign(User mechanic) {
        responsable = mechanic;
        estado = RepairOrderStatus.ASIGNADA;
        updatedAt = Instant.now();
    }

    /** Registra la entrega interna al área de diagnóstico sin ejecutar diagnóstico técnico. */
    public void deliverToDiagnosis(User actor) {
        estado = RepairOrderStatus.DIAGNOSTICO;
        entregadoDiagnosticoPor = actor;
        entregadoDiagnosticoAt = Instant.now();
        updatedAt = entregadoDiagnosticoAt;
    }

    /** Cancela de forma lógica y conserva el motivo y las asociaciones históricas. */
    public void cancel(User actor, String reason) {
        estado = RepairOrderStatus.CANCELADA;
        canceladoPor = actor;
        canceladoAt = Instant.now();
        motivoCancelacion = reason.trim();
        updatedAt = canceladoAt;
    }

    private void applyReception(OrderReceptionRequest request, byte[] evidence, String evidenceType) {
        kilometrajeIngreso = request.kilometrajeIngreso();
        nivelCombustible = request.nivelCombustible();
        motivoIngreso = request.motivoIngreso().trim();
        condicionesIngreso = request.condicionesIngreso().trim();
        if (evidence != null) {
            evidencia = evidence;
            evidenciaTipo = evidenceType;
        }
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getFolio() { return folio; }
    public Long getTallerId() { return tallerId; }
    public Client getClient() { return client; }
    public Vehicle getVehicle() { return vehicle; }
    public RepairOrderStatus getEstado() { return estado; }
    public Long getKilometrajeIngreso() { return kilometrajeIngreso; }
    public FuelLevel getNivelCombustible() { return nivelCombustible; }
    public String getMotivoIngreso() { return motivoIngreso; }
    public String getCondicionesIngreso() { return condicionesIngreso; }
    public byte[] getEvidencia() { return evidencia; }
    public String getEvidenciaTipo() { return evidenciaTipo; }
    public User getAbiertoPor() { return abiertoPor; }
    public User getResponsable() { return responsable; }
    public Instant getEntregadoDiagnosticoAt() { return entregadoDiagnosticoAt; }
    public Instant getCanceladoAt() { return canceladoAt; }
    public String getMotivoCancelacion() { return motivoCancelacion; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
