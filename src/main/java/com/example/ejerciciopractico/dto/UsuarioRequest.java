package com.example.ejerciciopractico.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UsuarioRequest (

  @NotBlank(message = "El nombre no puede estar vacío")
  String nombre,

  @NotNull(message = "La edad es obligatoria")
  @Positive(message = "La edad debe ser mayor que 0")
  Integer edad
){}
