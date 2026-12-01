package mx.tallernorte.api.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Motivo obligatorio que justifica una cancelación administrativa. */
public record OrderCancellationRequest(@NotBlank @Size(max = 500) String motivo) {}
