package mx.tallernorte.api.vehicle;
import jakarta.validation.constraints.*;
/** Datos obligatorios de alta o actualización de la ficha de un vehículo. */
public record VehicleRequest(@NotBlank @Size(max=9) String placa,@NotBlank @Size(max=50) String marca,@NotBlank @Size(max=50) String modelo,@NotBlank @Pattern(regexp="^[A-HJ-NPR-Z0-9]{17}$",message="VIN inválido: usa 17 caracteres mayúsculos sin I, O o Q.") String numeroSerie,@NotNull @Min(1950) Integer anio,@NotBlank @Size(max=50) String version,@NotBlank @Size(max=50) String color,@PositiveOrZero Long kilometraje) {}
