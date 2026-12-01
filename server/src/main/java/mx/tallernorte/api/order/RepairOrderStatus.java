package mx.tallernorte.api.order;

/** Estados incluidos exclusivamente en el incremento de recepción y traspaso interno. */
public enum RepairOrderStatus {
    RECEPCION,
    ASIGNADA,
    DIAGNOSTICO,
    CANCELADA
}
