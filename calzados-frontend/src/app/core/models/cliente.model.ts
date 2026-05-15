export interface ClienteRequest {
  nombre: string;
  tipoDocumento: 'DNI' | 'RUC';
  numeroDocumento: string;
  telefono?: string;
}

export interface ClienteResponse {
  idCliente: number;
  nombre: string;
  tipoDocumento: string;
  numeroDocumento: string;
  telefono?: string;
  pedidosEntregados: number;
  esNuevo: boolean;
}