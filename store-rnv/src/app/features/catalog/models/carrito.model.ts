export interface CarritoLinea {
    id: number;
    productoId: number;
    productoNombre: string;
    imagenUrl: string | null;
    precioUnitario: number;
    cantidad: number;
    subtotal: number;
    stockDisponible: number;
  }
  
  export interface Carrito {
    items: CarritoLinea[];
    totalItems: number;
    total: number;
  }
  
  export interface CarritoItemRequest {
    productoId: number;
    cantidad: number;
  }
  
  export interface CarritoCantidadRequest {
    cantidad: number;
  }