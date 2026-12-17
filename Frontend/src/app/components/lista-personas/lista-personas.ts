import {
  ChangeDetectionStrategy,
  Component,
  EventEmitter,
  Input,
  OnChanges,
  Output,
  SimpleChanges,
} from '@angular/core';

import { NgFor, NgIf } from '@angular/common';

import {Persona} from '../../models/persona.model';

@Component({
  selector: 'app-lista-personas',
  imports: [NgFor, NgIf],
  templateUrl: './lista-personas.html',
  styleUrl: './lista-personas.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})

export class ListaPersonas implements OnChanges{
  @Input() personas: Persona[] = [];
  @Input() edadMaxima: number | null = null;
  @Input() titulo = '';
  @Output() consultarEdadMaxima = new EventEmitter<void>();


  filtro = '';
  seleccionada: Persona | null = null;

  get personasFiltradas(): Persona[] {
    const termino = this.filtro.trim().toLowerCase();
    return this.personas.filter((p) => p.nombre.toLowerCase().includes(termino));
  }

  ngOnChanges(cambios: SimpleChanges): void {
    if (cambios['personas']) {
      this.seleccionada =
        this.personas.find((p) => p.nombre === this.seleccionada?.nombre) ?? null;
    }
  }

  onFiltroChange(valor: string): void {
    this.filtro = valor;
    if (this.seleccionada && !this.personasFiltradas.includes(this.seleccionada)) {
      this.seleccionada = null;
    }
  }

  seleccionar(persona: Persona): void {
    this.seleccionada = persona;
  }

  trackByNombre(_: number, persona: Persona): string {
    return persona.nombre;
  }
}
