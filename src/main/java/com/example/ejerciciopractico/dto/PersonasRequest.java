package com.example.ejerciciopractico.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PersonasRequest(
  @NotEmpty(message = "El listado no puede estar vacío")
  List<@NotNull(message = "Hay una persona nula en el listado")
                                @Valid UsuarioRequest> personas
){ }
