export interface ProductoRequest {
  modelo: string;
  temporada: string;
  urlImagen?: string;
  precioDocena: number;
  stock: number;
}

export interface ProductoResponse {
  idProducto: number;
  modelo: string;
  temporada: string;
  urlImagen?: string;
  precioDocena: number;
  stock: number;
}