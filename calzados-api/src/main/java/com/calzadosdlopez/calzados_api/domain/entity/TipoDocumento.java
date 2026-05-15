package com.calzadosdlopez.calzados_api.domain.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TipoDocumento {
    DNI("Documento Nacional de Identidad", 8),
    RUC("Registro Único de Contribuyentes", 11);

    private final String descripcion;
    private final int longitud;
}