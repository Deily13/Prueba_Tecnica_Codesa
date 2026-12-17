package com.example.ejerciciopractico.exception;

import com.example.ejerciciopractico.controller.UsuarioController;
import com.example.ejerciciopractico.service.ProcesadorPersonas;
import com.example.ejerciciopractico.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class GlobalExceptionHandlerTest {

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc = construirMockMvc(new UsuarioService(new ProcesadorPersonas()));
  }

  private MockMvc construirMockMvc(UsuarioService service) {
    return MockMvcBuilders
      .standaloneSetup(new UsuarioController(service))
      .setControllerAdvice(new GlobalExceptionHandler())
      .build();
  }

  @Test
  void postValidoResponde200() throws Exception {
    mockMvc.perform(post("/usuarios")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"nombre\":\"Ana\",\"edad\":25}"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.edadImpar").value(true));
  }

  @Test
  void nombreVacioResponde400() throws Exception {
    mockMvc.perform(post("/usuarios")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"nombre\":\"\",\"edad\":25}"))
      .andExpect(status().isBadRequest())
      .andExpect(jsonPath("$.status").value(400))
      .andExpect(jsonPath("$.mensaje").value("nombre: El nombre no puede estar vacío"))
      .andExpect(jsonPath("$.timestamp").exists());
  }

  @Test
  void edadCeroResponde400() throws Exception {
    mockMvc.perform(post("/usuarios")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"nombre\":\"Juan\",\"edad\":0}"))
      .andExpect(status().isBadRequest())
      .andExpect(jsonPath("$.mensaje").value("edad: La edad debe ser mayor que 0"));
  }

  @Test
  void edadAusenteResponde400() throws Exception {
    mockMvc.perform(post("/usuarios")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"nombre\":\"Juan\"}"))
      .andExpect(status().isBadRequest())
      .andExpect(jsonPath("$.mensaje").value("edad: La edad es obligatoria"));
  }

  @Test
  void tipoIncorrectoResponde400() throws Exception {
    mockMvc.perform(post("/usuarios")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"nombre\":\"Juan\",\"edad\":\"abc\"}"))
      .andExpect(status().isBadRequest())
      .andExpect(jsonPath("$.mensaje").value("JSON inválido o con tipos de datos incorrectos"));
  }

  @Test
  void validacionExceptionResponde400ConSuMensaje() throws Exception {
    mockMvc.perform(post("/usuarios/procesar")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"María\":-5}"))
      .andExpect(status().isBadRequest())
      .andExpect(jsonPath("$.status").value(400))
      .andExpect(jsonPath("$.mensaje").value("Número inválido (negativo): -5 para María"));
  }

  @Test
  void errorInesperadoResponde500SinExponerDetalles() throws Exception {
    UsuarioService serviceQueFalla = new UsuarioService(new ProcesadorPersonas()) {
      @Override
      public Map<String, Integer> listaBase() {
        throw new IllegalStateException("detalle interno que no debe salir");
      }
    };

    construirMockMvc(serviceQueFalla).perform(get("/usuarios/lista"))
      .andExpect(status().isInternalServerError())
      .andExpect(jsonPath("$.status").value(500))
      .andExpect(jsonPath("$.mensaje").value("Error interno del servidor"));
  }

  @Test
  void metodoNoPermitidoConservaElCodigo405() throws Exception {
    mockMvc.perform(get("/usuarios"))
      .andExpect(status().isMethodNotAllowed());
  }

  @Test
  void contentTypeNoSoportadoConservaElCodigo415() throws Exception {
    mockMvc.perform(post("/usuarios")
        .contentType(MediaType.TEXT_PLAIN)
        .content("hola"))
      .andExpect(status().isUnsupportedMediaType());
  }
}
