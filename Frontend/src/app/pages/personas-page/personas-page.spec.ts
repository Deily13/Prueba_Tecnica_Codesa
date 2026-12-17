import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';

import { Persona } from '../../models/persona.model';
import { PersonaService } from '../../services/persona.service';
import { PersonasPage } from './personas-page.component';

const INICIAL: Persona[] = [
  { nombre: 'Ana', edad: 25 },
  { nombre: 'Carlos', edad: 30 },
  { nombre: 'Juan', edad: 17 },
  { nombre: 'María', edad: -5 },
];

const errorNegativo = new HttpErrorResponse({
  status: 400,
  error: { status: 400, mensaje: 'Número inválido (negativo): -5 para María', timestamp: '' },
});

const servicioFalso: Partial<PersonaService> = {
  obtenerPersonas: () => of(INICIAL),
  aplicarReglas: (personas: Persona[]) =>
    personas.some((p) => p.edad < 0)
      ? throwError(() => errorNegativo)
      : of(personas.filter((p) => p.edad % 2 !== 0)),
  obtenerEdadMaxima: (personas: Persona[]) =>
    of({ edadMaxima: Math.max(...personas.map((p) => p.edad)) }),
};

async function crearPagina(
  servicio: Partial<PersonaService> = servicioFalso
): Promise<{ fixture: ComponentFixture<PersonasPage>; host: HTMLElement }> {
  await TestBed.configureTestingModule({
    imports: [PersonasPage],
    providers: [{ provide: PersonaService, useValue: servicio }],
  }).compileComponents();

  const fixture = TestBed.createComponent(PersonasPage);
  fixture.detectChanges();
  return { fixture, host: fixture.nativeElement as HTMLElement };
}

function nombres(host: HTMLElement): string[] {
  return Array.from(host.querySelectorAll('li button')).map((b) => (b.textContent ?? '').trim());
}

function botonConTexto(host: HTMLElement, texto: string): HTMLButtonElement | undefined {
  return Array.from(host.querySelectorAll('button')).find(
    (b) => (b.textContent ?? '').trim() === texto
  ) as HTMLButtonElement | undefined;
}

function pulsar(fixture: ComponentFixture<PersonasPage>, host: HTMLElement, texto: string): void {
  botonConTexto(host, texto)?.click();
  fixture.detectChanges();
}

describe('PersonasPage', () => {
  it('muestra la lista inicial, con los nombres inválidos incluidos', async () => {
    const { host } = await crearPagina();

    expect(nombres(host)).toEqual(['Ana', 'Carlos', 'Juan', 'María']);
    expect(host.textContent).toContain('Mostrando: Lista inicial');
  });

  it('al aplicar las reglas a la lista inicial muestra el error con el número inválido', async () => {
    const { fixture, host } = await crearPagina();

    pulsar(fixture, host, 'Aplicar reglas');

    const alerta = host.querySelector('[role="alert"]');
    expect(alerta?.textContent).toContain('Número inválido (negativo): -5 para María');
    expect(nombres(host)).toEqual(['Ana', 'Carlos', 'Juan', 'María']);
  });

  it('ofrece excluir inválidos solo después del error', async () => {
    const { fixture, host } = await crearPagina();
    expect(botonConTexto(host, 'Excluir inválidos')).toBeUndefined();

    pulsar(fixture, host, 'Aplicar reglas');

    expect(botonConTexto(host, 'Excluir inválidos')).toBeDefined();
  });

  it('completa el flujo: error, excluir inválidos y aplicar reglas deja solo los impares', async () => {
    const { fixture, host } = await crearPagina();

    pulsar(fixture, host, 'Aplicar reglas');
    pulsar(fixture, host, 'Excluir inválidos');

    expect(nombres(host)).toEqual(['Ana', 'Carlos', 'Juan']);
    expect(host.textContent).toContain('Mostrando: Lista sin inválidos');

    pulsar(fixture, host, 'Aplicar reglas');

    expect(nombres(host)).toEqual(['Ana', 'Juan']);
    expect(host.textContent).toContain('Mostrando: Solo impares');
    expect(host.querySelector('[role="alert"]')).toBeNull();
  });

  it('restablecer vuelve a la lista inicial', async () => {
    const { fixture, host } = await crearPagina();

    pulsar(fixture, host, 'Aplicar reglas');
    pulsar(fixture, host, 'Excluir inválidos');
    pulsar(fixture, host, 'Restablecer lista');

    expect(nombres(host)).toEqual(['Ana', 'Carlos', 'Juan', 'María']);
    expect(host.textContent).toContain('Mostrando: Lista inicial');
  });

  it('consulta la edad máxima al backend y la muestra', async () => {
    const { fixture, host } = await crearPagina();

    pulsar(fixture, host, 'Consultar edad máxima');

    expect(host.textContent).toContain('Edad máxima del listado: 30');
  });

  it('reinicia la edad máxima cuando cambia la lista', async () => {
    const { fixture, host } = await crearPagina();

    pulsar(fixture, host, 'Consultar edad máxima');
    pulsar(fixture, host, 'Restablecer lista');

    expect(host.textContent).not.toContain('Edad máxima del listado');
  });

  it('muestra un mensaje genérico cuando no hay conexión con el servidor', async () => {
    const sinConexion: Partial<PersonaService> = {
      obtenerPersonas: () => throwError(() => new HttpErrorResponse({ status: 0 })),
    };

    const { host } = await crearPagina(sinConexion);

    const alerta = host.querySelector('[role="alert"]');
    expect(alerta?.textContent).toContain('No se pudo conectar con el servidor');
  });
});
