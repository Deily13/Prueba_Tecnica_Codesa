package com.example.ejerciciopractico.service;

import com.example.ejerciciopractico.exception.ValidacionException;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ProcesadorPersonasTest {

  private final ProcesadorPersonas procesador = new ProcesadorPersonas();

  @Test
  void lanzaExcepcionSiEsNull() {
    assertThrows(ValidacionException.class, () -> procesador.procesar(null));
  }

  @Test
  void lanzaExcepcionSiEstaVacio() {
    assertThrows(ValidacionException.class, () -> procesador.procesar(new HashMap<>()));
  }

  @Test
  void lanzaExcepcionSiHayEdadNula() {
    Map<String, Integer> personas = new HashMap<>();
    personas.put("Ana", null);

    ValidacionException ex = assertThrows(ValidacionException.class,
      () -> procesador.procesar(personas));
    assertTrue(ex.getMessage().contains("Ana"));
  }

  @Test
  void lanzaExcepcionSiHayNegativoEIncluyeNombreYValor() {
    Map<String, Integer> personas = new HashMap<>();
    personas.put("María", -5);

    ValidacionException ex = assertThrows(ValidacionException.class,
      () -> procesador.procesar(personas));
    assertTrue(ex.getMessage().contains("negativo"));
    assertTrue(ex.getMessage().contains("María"));
    assertTrue(ex.getMessage().contains("-5"));
  }

  @Test
  void datosOriginalesLanzanExcepcionPorNegativos() {
    Map<String, Integer> personas = new HashMap<>();
    personas.put("Ana", 25);
    personas.put("Carlos", 30);
    personas.put("María", -5);
    personas.put("Juan", 17);
    personas.put("Laura", 42);
    personas.put("Pedro", -12);
    personas.put("Sofía", 29);
    personas.put("Diego", 36);
    personas.put("Elena", -8);
    personas.put("Miguel", 33);

    ValidacionException ex = assertThrows(ValidacionException.class,
      () -> procesador.procesar(personas));
    assertTrue(ex.getMessage().contains("negativo"));
  }

  @Test
  void retornaSoloImparesSinNegativos() {
    Map<String, Integer> personas = new HashMap<>();
    personas.put("Ana", 25);
    personas.put("Carlos", 30);
    personas.put("Juan", 17);
    personas.put("Laura", 42);
    personas.put("Sofía", 29);
    personas.put("Diego", 36);
    personas.put("Miguel", 33);

    Map<String, Integer> resultado = procesador.procesar(personas);

    assertEquals(4, resultado.size());
    assertEquals(25, resultado.get("Ana"));
    assertEquals(17, resultado.get("Juan"));
    assertEquals(29, resultado.get("Sofía"));
    assertEquals(33, resultado.get("Miguel"));
    assertFalse(resultado.containsKey("Carlos"));
  }

  @Test
  void cerosNoSeIncluyenPorqueEsPar() {
    Map<String, Integer> personas = new HashMap<>();
    personas.put("Bebé", 0);
    personas.put("Ana", 1);

    Map<String, Integer> resultado = procesador.procesar(personas);

    assertEquals(1, resultado.size());
    assertFalse(resultado.containsKey("Bebé"));
    assertEquals(1, resultado.get("Ana"));
  }

  @Test
  void retornaMapaVacioSiTodasLasEdadesSonPares() {
    Map<String, Integer> personas = new HashMap<>();
    personas.put("Carlos", 30);
    personas.put("Laura", 42);

    Map<String, Integer> resultado = procesador.procesar(personas);

    assertNotNull(resultado);
    assertTrue(resultado.isEmpty());
  }

  @Test
  void conservaElOrdenDeInsercion() {
    Map<String, Integer> personas = new LinkedHashMap<>();
    personas.put("Zoe", 21);
    personas.put("Ana", 25);
    personas.put("Mario", 33);
    personas.put("Beto", 40);

    Map<String, Integer> resultado = procesador.procesar(personas);

    assertEquals(List.of("Zoe", "Ana", "Mario"), List.copyOf(resultado.keySet()));
  }

  @Test
  void noModificaElMapaOriginal() {
    Map<String, Integer> personas = new LinkedHashMap<>();
    personas.put("Ana", 25);
    personas.put("Carlos", 30);

    procesador.procesar(personas);

    assertEquals(2, personas.size());
    assertEquals(30, personas.get("Carlos"));
  }
}
