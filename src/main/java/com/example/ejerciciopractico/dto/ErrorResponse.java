package com.example.ejerciciopractico.dto;

import java.time.Instant;

public record ErrorResponse (int status, String mensaje, Instant timestamp) {
  public ErrorResponse(int status, String mensaje) {
    this(status, mensaje, Instant.now());
  }
}
