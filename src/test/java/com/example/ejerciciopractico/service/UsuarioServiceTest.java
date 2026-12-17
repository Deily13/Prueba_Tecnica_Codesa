package com.example.ejerciciopractico.service;

import com.example.ejerciciopractico.dto.EdadMaximaResponse;
import com.example.ejerciciopractico.dto.PersonasRequest;
import com.example.ejerciciopractico.dto.UsuarioRequest;
import com.example.ejerciciopractico.dto.UsuarioResponse;
import com.example.ejerciciopractico.exception.ValidacionException;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class UsuarioServiceTest {

  private final UsuarioService service = new UsuarioService(new ProcesadorPersonas());

  @Test
  void listaBaseRetornaLosDiezDatosOriginales() {
    Map<String, Integer> base = service.listaBase();

    assertEquals(10, base.size());
    assertEquals(25, base.get("Ana"));
    assertEquals(-5, base.get("María"));
    assertEquals(-12, base.get("Pedro"));
    assertEquals(-8, base.get("Elena"));
  }

  @Test
  void aplicarReglasConListaBaseLanzaExcepcionPorNegativos() {
    Map<String, Integer> base = service.listaBase();

    ValidacionException ex = assertThrows(ValidacionException.class,
      () -> service.aplicarReglas(base));
    assertTrue(ex.getMessage().contains("negativo"));
  }

  @Test
  void aplicarReglasRetornaSoloImpares() {
    Map<String, Integer> personas = new HashMap<>();
    personas.put("Ana", 25);
    personas.put("Carlos", 30);
    personas.put("Juan", 17);
    personas.put("Laura", 42);
    personas.put("Sofía", 29);
    personas.put("Miguel", 33);

    Map<String, Integer> resultado = service.aplicarReglas(personas);

    assertEquals(4, resultado.size());
    assertEquals(25, resultado.get("Ana"));
    assertEquals(17, resultado.get("Juan"));
    assertEquals(29, resultado.get("Sofía"));
    assertEquals(33, resultado.get("Miguel"));
    assertFalse(resultado.containsKey("Carlos"));
    assertFalse(resultado.containsKey("Laura"));
  }

  @Test
  void procesarMarcaEdadImpar() {
    UsuarioResponse response = service.procesar(new UsuarioRequest("Ana", 25));

    assertEquals("Ana", response.nombre());
    assertEquals(25, response.edad());
    assertTrue(response.edadImpar());
  }

  @Test
  void procesarMarcaEdadPar() {
    UsuarioResponse response = service.procesar(new UsuarioRequest("Carlos", 30));

    assertFalse(response.edadImpar());
  }

  @Test
  void procesarRecortaEspaciosDelNombre() {
    UsuarioResponse response = service.procesar(new UsuarioRequest("  Ana  ", 25));

    assertEquals("Ana", response.nombre());
  }

  @Test
  void procesarLanzaExcepcionConEdadNegativa() {
    assertThrows(ValidacionException.class,
      () -> service.procesar(new UsuarioRequest("María", -5)));
  }

  @Test
  void edadMaximaRetornaLaMayorEdad() {
    PersonasRequest request = new PersonasRequest(List.of(
      new UsuarioRequest("Ana", 25),
      new UsuarioRequest("Laura", 42),
      new UsuarioRequest("Juan", 17)));

    EdadMaximaResponse response = service.edadMaxima(request);

    assertEquals(42, response.edadMaxima());
  }

  @Test
  void edadMaximaLanzaExcepcionSiLaListaEstaVacia() {
    PersonasRequest request = new PersonasRequest(List.of());

    assertThrows(ValidacionException.class, () -> service.edadMaxima(request));
  }
}
