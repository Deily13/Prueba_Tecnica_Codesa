package com.example.ejerciciopractico.service;

import com.example.ejerciciopractico.dto.EdadMaximaResponse;
import com.example.ejerciciopractico.dto.PersonasRequest;
import com.example.ejerciciopractico.dto.UsuarioRequest;
import com.example.ejerciciopractico.dto.UsuarioResponse;
import com.example.ejerciciopractico.exception.ValidacionException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;


@Service
public class UsuarioService {

  private final ProcesadorPersonas procesadorPersonas;

  public UsuarioService(ProcesadorPersonas procesadorPersonas) {
    this.procesadorPersonas = procesadorPersonas;
  }

  public UsuarioResponse procesar(UsuarioRequest request) {
    String nombre = request.nombre().trim();
    Integer edad = request.edad();

    Map<String, Integer> impares = procesadorPersonas.procesar(Map.of(nombre, edad));

    return new UsuarioResponse(nombre, edad, !impares.isEmpty());
  }

  public Map<String, Integer> listaBase() {
    HashMap<String, Integer> personas = new HashMap<String, Integer>() {{
      put("Ana", 25);
      put("Carlos", 30);
      put("María", -5);
      put("Juan", 17);
      put("Laura", 42);
      put("Pedro", -12);
      put("Sofía", 29);
      put("Diego", 36);
      put("Elena", -8);
      put("Miguel", 33);
    }};

    return personas;
  }

  public Map<String, Integer> aplicarReglas(Map<String, Integer> personas) {
    return procesadorPersonas.procesar(personas);
  }

  public EdadMaximaResponse edadMaxima(PersonasRequest request) {
    Integer maxima = request.personas().stream()
      .map(UsuarioRequest::edad)
      .max(Integer::compare)
      .orElseThrow(() -> new ValidacionException("El listado de personas está vacío"));

    return new EdadMaximaResponse(maxima);
  }
}
