package com.example.ejerciciopractico.exception;

import com.example.ejerciciopractico.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidacionCampos(MethodArgumentNotValidException ex) {
    String mensaje = ex.getBindingResult().getFieldErrors().stream()
      .map(error -> error.getField() + ": " + error.getDefaultMessage())
      .collect(Collectors.joining("; "));
    return badRequest(mensaje);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> handleJsonInvalido(HttpMessageNotReadableException ex) {
    return badRequest("JSON inválido o con tipos de datos incorrectos");
  }

  @ExceptionHandler(ValidacionException.class)
  public ResponseEntity<ErrorResponse> handleValidacionNegocio(ValidacionException ex) {
    return badRequest(ex.getMessage());
  }

  private ResponseEntity<ErrorResponse> badRequest(String mensaje) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
      .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), mensaje));
  }

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleInesperado(Exception ex) {
    if (ex instanceof org.springframework.web.ErrorResponse errorSpring) {
      int status = errorSpring.getStatusCode().value();
      String detalle = errorSpring.getBody().getDetail();
      return ResponseEntity.status(status)
        .body(new ErrorResponse(status, detalle != null ? detalle : "Solicitud no válida"));
    }
    log.error("Error inesperado", ex);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
      .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Error interno del servidor"));
  }
}
