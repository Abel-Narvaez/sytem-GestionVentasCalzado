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
  detalles: ItemPedidoResponse[];
}