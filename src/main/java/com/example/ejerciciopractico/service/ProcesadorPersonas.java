package com.example.ejerciciopractico.service;

import com.example.ejerciciopractico.exception.ValidacionException;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class ProcesadorPersonas {

  public Map<String, Integer> procesar(Map<String, Integer> personas) {
    validar(personas);

    Map<String, Integer> resultado = new LinkedHashMap<>();
    for (Map.Entry<String, Integer> entry : personas.entrySet()) {
      if (esImpar(entry.getValue())) {
        resultado.put(entry.getKey(), entry.getValue());
      }
    }
    return resultado;
  }

  private void validar(Map<String, Integer> personas) {
    if (personas == null || personas.isEmpty()) {
      throw new ValidacionException("El mapa de personas es null o está vacío");
    }
    for (Map.Entry<String, Integer> entry : personas.entrySet()) {
      if (entry.getValue() == null) {
        throw new ValidacionException("Edad nula para " + entry.getKey());
      }

      if (entry.getValue() < 0) {
        throw new ValidacionException("Número inválido (negativo): " + entry.getValue()
          + " para " + entry.getKey());
      }
    }
  }

  private boolean esImpar(int numero) {
    return numero % 2 != 0;
  }
}
