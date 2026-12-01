package mx.tallernorte.api.status;

import jakarta.persistence.*;
import java.time.Instant;

/** Catálogo persistente de estados operativos con eliminación suave. */
@Entity @Table(name="estatus")
public class StatusCatalog {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(nullable=false,length=40) private String nombre;
  @Column(nullable=false,length=255) private String descripcion;
  @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt=Instant.now();
  @Column(name="updated_at",nullable=false) private Instant updatedAt=Instant.now();
  @Column(name="deleted_at") private Instant deletedAt;
  @Column(name="deleted_by") private Long deletedBy;
  protected StatusCatalog() {}
  /** Crea un estado normalizando su nombre para comparaciones consistentes. */
  public StatusCatalog(String nombre,String descripcion){this.nombre=nombre.trim().toLowerCase();this.descripcion=descripcion.trim();}
  /** Actualiza los campos editables sin alterar identidad ni fecha de creación. */
  public void update(String nombre,String descripcion){this.nombre=nombre.trim().toLowerCase();this.descripcion=descripcion.trim();this.updatedAt=Instant.now();}
  /** Marca el estado como eliminado conservando el registro y su auditoría. */
  public void softDelete(Long userId){deletedAt=Instant.now();deletedBy=userId;updatedAt=deletedAt;}
  public Long getId(){return id;} public String getNombre(){return nombre;} public String getDescripcion(){return descripcion;}
  public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;} public Instant getDeletedAt(){return deletedAt;}
}
