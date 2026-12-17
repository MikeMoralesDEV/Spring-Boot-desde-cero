package com.example.apirelacional.excepcion;

import java.time.Instant;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ErrorApi {
    public record Respuesta(Instant fecha, int estado, String mensaje, Map<String, String> campos) {}

    public static class Problema extends RuntimeException {
        final HttpStatus estado;
        public Problema(HttpStatus estado, String mensaje) { super(mensaje); this.estado = estado; }
    }

    @ExceptionHandler(Problema.class)
    ResponseEntity<Respuesta> problema(Problema ex) {
        return respuesta(ex.estado, ex.getMessage(), Map.of());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Respuesta> validacion(MethodArgumentNotValidException ex) {
        Map<String, String> campos = new TreeMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e -> campos.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return respuesta(HttpStatus.BAD_REQUEST, "Revisa los campos enviados", campos);
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Respuesta> json(HttpMessageNotReadableException ex) {
        return respuesta(HttpStatus.BAD_REQUEST, "JSON ausente, mal formado o con campos o tipos no válidos", Map.of());
    }
    // La FK es la última defensa incluso si se crea un animal entre la
    // comprobación y el borrado. No se muestran detalles internos de SQL.
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Respuesta> integridad(DataIntegrityViolationException ex) {
        return respuesta(HttpStatus.CONFLICT, "La operación incumple una restricción de integridad", Map.of());
    }
    private ResponseEntity<Respuesta> respuesta(HttpStatus estado, String mensaje, Map<String, String> campos) {
        return ResponseEntity.status(estado).body(new Respuesta(Instant.now(), estado.value(), mensaje, campos));
    }
}
