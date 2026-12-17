import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';

import { EdadMaximaResponse, Persona, PersonasRequest } from '../models/persona.model';

@Injectable({ providedIn: 'root' })
export class PersonaService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/usuarios';

  obtenerPersonas(): Observable<Persona[]> {
    return this.http
      .get<Record<string, number>>(`${this.baseUrl}/lista`)
      .pipe(map((mapa) => this.aPersonas(mapa)));
  }

  aplicarReglas(personas: Persona[]): Observable<Persona[]> {
    const body: Record<string, number> = Object.fromEntries(
      personas.map((p) => [p.nombre, p.edad] as const)
    );
    return this.http
      .post<Record<string, number>>(`${this.baseUrl}/procesar`, body)
      .pipe(map((mapa) => this.aPersonas(mapa)));
  }

  obtenerEdadMaxima(personas: Persona[]): Observable<EdadMaximaResponse> {
    const body: PersonasRequest = { personas };
    return this.http.post<EdadMaximaResponse>(`${this.baseUrl}/edad-maxima`, body);
  }

  private aPersonas(mapa: Record<string, number>): Persona[] {
    return Object.entries(mapa)
      .map(([nombre, edad]) => ({ nombre, edad }))
      .sort((a, b) => a.nombre.localeCompare(b.nombre, 'es'));
  }
}
