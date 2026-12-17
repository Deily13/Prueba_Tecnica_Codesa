import { NgIf } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import {
  ChangeDetectionStrategy,
  Component,
  OnInit,
  computed,
  inject,
  signal,
} from '@angular/core';

import { ListaPersonas } from '../../components/lista-personas/lista-personas';
import { ApiError, Persona, Vista } from '../../models/persona.model';
import { PersonaService } from '../../services/persona.service';

@Component({
  selector: 'app-personas-page',
  imports: [NgIf, ListaPersonas],
  templateUrl: './personas-page.component.html',
  styleUrl: './personas-page.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PersonasPage implements OnInit {
  private readonly personaService = inject(PersonaService);

  readonly etiquetas: Record<Vista, string> = {
    inicial: 'Lista inicial',
    'sin-invalidos': 'Lista sin inválidos',
    impares: 'Solo impares',
  };

  readonly personas = signal<Persona[]>([]);
  readonly vista = signal<Vista>('inicial');
  readonly edadMaxima = signal<number | null>(null);
  readonly error = signal<string | null>(null);

  readonly puedeExcluir = computed(
    () => this.error() !== null && this.personas().some((p) => p.edad < 0)
  );

  ngOnInit(): void {
    this.cargarLista();
  }

  cargarLista(): void {
    this.personaService.obtenerPersonas().subscribe({
      next: (personas) => this.mostrar(personas, 'inicial'),
      error: (e: HttpErrorResponse) => this.error.set(this.mensajeDeError(e)),
    });
  }

  aplicarReglas(): void {
    this.personaService.aplicarReglas(this.personas()).subscribe({
      next: (impares) => this.mostrar(impares, 'impares'),
      error: (e: HttpErrorResponse) => this.error.set(this.mensajeDeError(e)),
    });
  }

  excluirInvalidos(): void {
    this.mostrar(
      this.personas().filter((p) => p.edad >= 0),
      'sin-invalidos'
    );
  }

  consultarEdadMaxima(): void {
    this.personaService.obtenerEdadMaxima(this.personas()).subscribe({
      next: (respuesta) => {
        this.error.set(null);
        this.edadMaxima.set(respuesta.edadMaxima);
      },
      error: (e: HttpErrorResponse) => this.error.set(this.mensajeDeError(e)),
    });
  }

  private mostrar(personas: Persona[], vista: Vista): void {
    this.personas.set(personas);
    this.vista.set(vista);
    this.edadMaxima.set(null);
    this.error.set(null);
  }

  private mensajeDeError(error: HttpErrorResponse): string {
    const api = error.error as Partial<ApiError> | null;
    return api?.mensaje ?? 'No se pudo conectar con el servidor';
  }
}
