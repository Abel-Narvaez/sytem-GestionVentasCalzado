package com.calzadosdlopez.calzados_api.domain.entity;

public enum EstadoPedido {
    PENDIENTE,
    REGISTRADO,
    PAGADO,
    EN_PRODUCCION,
    ENTREGADO,
    ANULADO;

    /**
     * CORRECCIÓN: PENDIENTE no tenía ninguna transición — caía en el default → false.
     * Un pedido recién creado nunca podía cambiar de estado.
     * Ahora PENDIENTE puede pasar a REGISTRADO (confirmar) o ANULADO (cancelar).
     * ENTREGADO y ANULADO son estados terminales: no permiten ninguna salida.
     */
    public boolean puedePasarA(EstadoPedido nuevo) {
        return switch (this) {
            case PENDIENTE     -> nuevo == REGISTRADO || nuevo == ANULADO;
            case REGISTRADO    -> nuevo == PAGADO     || nuevo == ANULADO;
            case PAGADO        -> nuevo == EN_PRODUCCION;
            case EN_PRODUCCION -> nuevo == ENTREGADO;
            default            -> false; // ENTREGADO y ANULADO son terminales
        };
    }
}