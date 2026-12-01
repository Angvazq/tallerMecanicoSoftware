package mx.tallernorte.api.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Datos capturados durante la recepción física del vehículo. */
public record OrderReceptionRequest(
    @NotNull Long clienteId,
    @NotNull Long vehiculoId,
    @NotNull @PositiveOrZero Long kilometrajeIngreso,
    @NotNull FuelLevel nivelCombustible,
    @NotBlank @Size(max = 1000) String motivoIngreso,
    @NotBlank @Size(max = 2000) String condicionesIngreso) {}
