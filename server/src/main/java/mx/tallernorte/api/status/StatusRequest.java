package mx.tallernorte.api.status;
import jakarta.validation.constraints.*;
/** Datos validados para crear o actualizar un estado. */
public record StatusRequest(@NotBlank @Size(max=40) String nombre,@NotBlank @Size(max=255) String descripcion) {}
