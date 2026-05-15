package com.calzadosdlopez.calzados_api.domain.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MetodoPago {
    EFECTIVO("Pago en efectivo en tienda"),
    YAPE("Transferencia vía Yape"),
    PLIN("Transferencia vía Plin"),
    TRANSFERENCIA_BANCARIA("Transferencia BCP/BBVA/Interbank"),
    TARJETA_CREDITO("Pago con tarjeta de crédito/débito");

    private final String descripcion;
}
