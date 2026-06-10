export interface UsuarioRequest {
  nombre: string;
  email: string;
  telefono?: string | null;
  direccion?: string | null;
  activo?: boolean;
}
