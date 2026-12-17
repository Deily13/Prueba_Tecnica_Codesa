export interface Persona {
  nombre: string;
  edad: number;
}

export interface PersonasRequest {
  personas: Persona[];
}

export interface EdadMaximaResponse {
  edadMaxima: number;
}

export interface ApiError {
  status: number;
  mensaje: string;
  timestamp: string;
}

export type Vista = 'inicial' | 'sin-invalidos' | 'impares';
