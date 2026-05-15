package com.calzadosdlopez.calzados_api.domain.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.stereotype.Component;

import com.calzadosdlopez.calzados_api.domain.entity.EstadoPedido;
import com.calzadosdlopez.calzados_api.domain.entity.ItemPedido;
import com.calzadosdlopez.calzados_api.domain.exception.BusinessRuleException;

@Component
public class PedidoValidator {

    /**
     * Valida que la transición de estado sea permitida según las reglas de negocio
     * definidas en EstadoPedido.puedePasarA().
     */
    public void validarTransicion(EstadoPedido actual, EstadoPedido nuevo) {
        if (!actual.puedePasarA(nuevo)) {
            throw new IllegalStateException(
                    "Transición no permitida de " + actual + " a " + nuevo);
        }
    }

    /**
     * Calcula el costo total de una lista de ítems usando BigDecimal
     * para evitar errores de punto flotante.
     */
    public BigDecimal calcularCostoTotal(List<ItemPedido> items) {
        return items.stream()
                .filter(i -> i.getPrecioMomento() != null && i.getCantidadDocenas() != null)
                .map(i -> i.getPrecioMomento()
                        .multiply(new BigDecimal(i.getCantidadDocenas())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Calcula el adelanto mínimo requerido:
     * - Clientes nuevos: 50% del costo total.
     * - Clientes recurrentes: sin requisito de adelanto mínimo (retorna 0).
     */
    public BigDecimal calcularAdelantoRequerido(BigDecimal costoTotal, Boolean esNuevo) {
        if (costoTotal == null) return BigDecimal.ZERO;
        BigDecimal porcentaje = Boolean.TRUE.equals(esNuevo)
                ? new BigDecimal("0.50")
                : BigDecimal.ZERO;
        return costoTotal.multiply(porcentaje).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Lanza BusinessRuleException si el cliente es nuevo y el adelanto
     * enviado es menor al 50% del total del pedido.
     */
    public void validarRequisitosClienteNuevo(Boolean esNuevo,
                                               BigDecimal total,
                                               BigDecimal adelanto) {
        if (Boolean.TRUE.equals(esNuevo)) {
            BigDecimal minimoRequerido = total.multiply(new BigDecimal("0.50"))
                    .setScale(2, RoundingMode.HALF_UP);
            if (adelanto == null || adelanto.compareTo(minimoRequerido) < 0) {
                throw new BusinessRuleException(
                        "Clientes nuevos requieren un adelanto mínimo del 50% ("
                        + minimoRequerido + ")");
            }
        }
    }
}