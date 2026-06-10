export type EstadoPedido =
  | 'PENDIENTE'
  | 'CONFIRMADO'
  | 'ENVIADO'
  | 'ENTREGADO'
  | 'CANCELADO';

export interface PedidoLinea {
  id: number;
  productoId: number;
  productoNombre: string;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
}

export interface Pedido {
  id: number;
  usuarioId: number;
  usuarioEmail: string;
  total: number;
  estado: EstadoPedido;
  direccionEnvio: string;
  fechaPedido: string;
  fechaActualizacion: string;
  items: PedidoLinea[];
}
