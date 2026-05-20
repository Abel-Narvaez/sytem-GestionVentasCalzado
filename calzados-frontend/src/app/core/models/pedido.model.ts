export type EstadoPedido =
  'PENDIENTE' | 'REGISTRADO' | 'PAGADO' |
  'EN_PRODUCCION' | 'ENTREGADO' | 'ANULADO';

export interface ItemPedidoRequest {
  idProducto: number;
  cantidadDocenas: number;
}

export interface ItemPedidoResponse {
  modeloProducto: string;
  cantidadDocenas: number;
  precioMomento: number;
  subtotal: number;
}

export interface PedidoRequest {
  clienteId: number;
  adelantoPago: number;
  fechaEntregaPactada: string;
  comentario?: string;        // ← NUEVO: opcional, no todo pedido lo requiere
  items: ItemPedidoRequest[];
}

export interface PedidoResponse {
  idPedido: number;
  nombreCliente: string;
  costoTotal: number;
  adelantoRequerido: number;
  adelantoPago: number;
  estado: EstadoPedido;
  fechaRegistro: string;
  fechaEntregaPactada: string;
  registradoPor: string;      // ← NUEVO: username del vendedor que creó el pedido
  comentario?: string;        // ← NUEVO: opcional, puede no existir
  detalles: ItemPedidoResponse[];
}