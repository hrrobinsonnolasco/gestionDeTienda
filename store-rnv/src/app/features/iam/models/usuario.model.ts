export interface Usuario {
    id: number;
    nombre: string;
    email: string;
    telefono: string | null;
    direccion: string | null;
    activo: boolean;
    fechaCreacion: string;
    fechaActualizacion: string;
  }