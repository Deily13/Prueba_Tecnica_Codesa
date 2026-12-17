package com.example.ejerciciopractico.controller;

import com.example.ejerciciopractico.dto.EdadMaximaResponse;
import com.example.ejerciciopractico.dto.PersonasRequest;
import com.example.ejerciciopractico.dto.UsuarioRequest;
import com.example.ejerciciopractico.dto.UsuarioResponse;
import com.example.ejerciciopractico.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

  private final UsuarioService usuarioService;

  public UsuarioController(UsuarioService usuarioService) {
    this.usuarioService = usuarioService;
  }

  @PostMapping
  public ResponseEntity<UsuarioResponse> procesar(@Valid @RequestBody UsuarioRequest request) {
    return ResponseEntity.ok(usuarioService.procesar(request));
  }

  @GetMapping("/lista")
  public ResponseEntity<Map<String, Integer>> lista() {
    return ResponseEntity.ok(usuarioService.listaBase());
  }

  @PostMapping("/procesar")
  public ResponseEntity<Map<String, Integer>> aplicarReglas(@RequestBody Map<String, Integer> personas) {
    return ResponseEntity.ok(usuarioService.aplicarReglas(personas));
  }

  @PostMapping("/edad-maxima")
  public ResponseEntity<EdadMaximaResponse> edadMaxima(@Valid @RequestBody PersonasRequest request) {
    return ResponseEntity.ok(usuarioService.edadMaxima(request));
  }
}



