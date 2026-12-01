package mx.tallernorte.api.vehicle;

import jakarta.persistence.*;
import java.time.Instant;
import mx.tallernorte.api.client.Client;
import mx.tallernorte.api.status.StatusCatalog;

/** Vehículo asociado a un cliente y un estatus, preparado para eliminación suave. */
@Entity
@Table(name = "vehiculos")
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id")
    private Client client;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estatus_id")
    private StatusCatalog status;
    @Column(nullable = false, length = 9)
    private String placa;
    @Column(nullable = false, length = 50)
    private String marca;
    @Column(nullable = false, length = 50)
    private String modelo;
    @Column(name = "numero_serie", nullable = false, length = 17)
    private String numeroSerie;
    @Column(nullable = false)
    private Integer anio;
    @Column(nullable = false, length = 50)
    private String version;
    @Column(nullable = false, length = 50)
    private String color;
    private Long kilometraje;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
    @Column(name = "deleted_at")
    private Instant deletedAt;
    @Column(name = "deleted_by")
    private Long deletedBy;

    protected Vehicle() {}

    /** Crea un vehículo normalizado y activo. */
    public Vehicle(Client client, StatusCatalog status, VehicleRequest request) {
        this.client = client;
        this.status = status;
        apply(request);
    }

    /** Actualiza únicamente la ficha vigente; el servicio conserva la versión anterior en auditoría. */
    public void update(VehicleRequest request) {
        apply(request);
        updatedAt = Instant.now();
    }

    /** Desactiva el vehículo sin eliminarlo físicamente ni perder sus relaciones históricas. */
    public void deactivate(Long userId) {
        deletedAt = Instant.now();
        deletedBy = userId;
        updatedAt = deletedAt;
    }

    /** Reactiva el mismo registro histórico sin crear un vehículo duplicado. */
    public void activate() {
        deletedAt = null;
        deletedBy = null;
        updatedAt = Instant.now();
    }

    private void apply(VehicleRequest request) {
        placa = request.placa().trim().toUpperCase();
        marca = request.marca().trim();
        modelo = request.modelo().trim();
        numeroSerie = request.numeroSerie().trim().toUpperCase();
        anio = request.anio();
        version = request.version().trim();
        color = request.color().trim();
        kilometraje = request.kilometraje();
    }

    public Long getId() { return id; }
    public Client getClient() { return client; }
    public StatusCatalog getStatus() { return status; }
    public String getPlaca() { return placa; }
    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public String getNumeroSerie() { return numeroSerie; }
    public Integer getAnio() { return anio; }
    public String getVersion() { return version; }
    public String getColor() { return color; }
    public Long getKilometraje() { return kilometraje; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getDeletedAt() { return deletedAt; }
}
