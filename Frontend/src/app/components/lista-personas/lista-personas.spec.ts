import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Persona } from '../../models/persona.model';
import { ListaPersonas } from './lista-personas';

const PERSONAS: Persona[] = [
  { nombre: 'Ana', edad: 25 },
  { nombre: 'María', edad: 5 },
  { nombre: 'Juan', edad: 17 },
  { nombre: 'Miguel', edad: 33 },
];

describe('ListaPersonas', () => {
  let fixture: ComponentFixture<ListaPersonas>;
  let host: HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [ListaPersonas] }).compileComponents();
    fixture = TestBed.createComponent(ListaPersonas);
    fixture.componentRef.setInput('personas', PERSONAS);
    fixture.detectChanges();
    host = fixture.nativeElement as HTMLElement;
  });

  function nombresVisibles(): string[] {
    return Array.from(host.querySelectorAll('li button')).map((b) => (b.textContent ?? '').trim());
  }

  function escribirFiltro(texto: string): void {
    const input = host.querySelector('input') as HTMLInputElement;
    input.value = texto;
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();
  }

  function pulsarNombre(nombre: string): void {
    const boton = Array.from(host.querySelectorAll('li button')).find(
      (b) => (b.textContent ?? '').trim() === nombre
    ) as HTMLButtonElement;
    boton.click();
    fixture.detectChanges();
  }

  function botonEdadMaxima(): HTMLButtonElement {
    return Array.from(host.querySelectorAll('button')).find((b) =>
      (b.textContent ?? '').includes('Consultar edad máxima')
    ) as HTMLButtonElement;
  }

  it('muestra solo los nombres, sin edades', () => {
    expect(nombresVisibles()).toEqual(['Ana', 'María', 'Juan', 'Miguel']);
    expect(/\d/.test(host.textContent ?? '')).toBe(false);
  });

  it('filtra por nombre sin distinguir mayúsculas', () => {
    escribirFiltro('AN');
    expect(nombresVisibles()).toEqual(['Ana', 'Juan']);

    escribirFiltro('mIgU');
    expect(nombresVisibles()).toEqual(['Miguel']);
  });

  it('avisa cuando ningún nombre coincide', () => {
    escribirFiltro('zzz');
    expect(nombresVisibles()).toEqual([]);
    expect(host.textContent).toContain('No hay nombres que coincidan.');
  });

  it('muestra la edad del nombre seleccionado', () => {
    pulsarNombre('Juan');
    expect(host.textContent).toContain('Edad de Juan: 17');
  });

  it('oculta la edad si el filtro deja fuera al seleccionado', () => {
    pulsarNombre('Juan');
    escribirFiltro('ana');
    expect(host.textContent).not.toContain('Edad de');
  });

  it('conserva la selección si el nombre sigue en la nueva lista y la limpia si no', () => {
    pulsarNombre('Juan');

    fixture.componentRef.setInput('personas', [
      { nombre: 'Juan', edad: 17 },
      { nombre: 'Ana', edad: 25 },
    ]);
    fixture.detectChanges();
    expect(host.textContent).toContain('Edad de Juan: 17');

    fixture.componentRef.setInput('personas', [{ nombre: 'Ana', edad: 25 }]);
    fixture.detectChanges();
    expect(host.textContent).not.toContain('Edad de');
  });

  it('emite el evento al pulsar consultar edad máxima', () => {
    let emitido = false;
    fixture.componentInstance.consultarEdadMaxima.subscribe(() => (emitido = true));

    botonEdadMaxima().click();

    expect(emitido).toBe(true);
  });

  it('muestra la edad máxima recibida por @Input', () => {
    fixture.componentRef.setInput('edadMaxima', 33);
    fixture.detectChanges();
    expect(host.textContent).toContain('Edad máxima del listado: 33');
  });

  it('deshabilita la consulta si no hay personas', () => {
    fixture.componentRef.setInput('personas', []);
    fixture.detectChanges();
    expect(botonEdadMaxima().disabled).toBe(true);
  });

  it('muestra el título de la vista recibido por @Input', () => {
    fixture.componentRef.setInput('titulo', 'Solo impares');
    fixture.detectChanges();
    expect(host.textContent).toContain('Mostrando: Solo impares');
  });
});
