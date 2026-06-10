export interface Producto {
  id: number;
  categoriaId: number;
  categoriaNombre: string;
  nombre: string;
  descripcion: string | null;
  precio: number;
  stock: number;
  sku: string | null;
  imagenUrl: string | null;
  activo: boolean;
  fechaCreacion: string;
}
