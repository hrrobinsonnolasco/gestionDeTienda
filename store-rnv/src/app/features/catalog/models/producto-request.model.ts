export interface ProductoRequest {
  categoriaId: number;
  nombre: string;
  descripcion?: string | null;
  precio: number;
  stock: number;
  sku?: string | null;
  imagenUrl?: string | null;
  activo?: boolean;
}
