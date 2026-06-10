import { HttpErrorResponse } from '@angular/common/http';

export function mensajeErrorApi(err: unknown, fallback: string): string {
  if (!(err instanceof HttpErrorResponse)) {
    return fallback;
  }
  const body = err.error;
  if (typeof body === 'string' && body.trim()) {
    return body;
  }
  if (body && typeof body === 'object') {
    const payload = body as { message?: string; details?: string[] };
    if (payload.details?.length) {
      return payload.details.join('. ');
    }
    if (payload.message) {
      return payload.message;
    }
  }
  if (err.status === 400) {
    return 'Datos inválidos. Revisa el formulario.';
  }
  if (err.status === 404) {
    return 'Registro no encontrado.';
  }
  return fallback;
}
