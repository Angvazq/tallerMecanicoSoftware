package mx.tallernorte.api.order;

import jakarta.validation.constraints.NotNull;

/** Identifica al Mecánico responsable que recibirá la orden en diagnóstico. */
public record OrderAssignmentRequest(@NotNull Long responsableId) {}
