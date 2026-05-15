package com.calzadosdlopez.calzados_api.infrastructure.config;

import java.time.LocalDateTime;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.calzadosdlopez.calzados_api.domain.exception.BusinessRuleException;
import com.calzadosdlopez.calzados_api.domain.exception.ResourceNotFoundException;
import com.calzadosdlopez.calzados_api.domain.exception.dto.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return buildResponse("RECURSO_NO_ENCONTRADO", ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ErrorResponse> handleBusinessRule(BusinessRuleException ex) {
        return buildResponse("REGLA_NEGOCIO_VIOLADA", ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .reduce("", (a, b) -> a.isEmpty() ? b : a + " | " + b);
        return buildResponse("ERROR_VALIDACION", mensaje, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        return buildResponse("ARGUMENTO_INVALIDO", ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalState(IllegalStateException ex) {
        return buildResponse("TRANSICION_ESTADO_INVALIDA", ex.getMessage(), HttpStatus.CONFLICT);
    }

    // CORRECCIÓN: AuthService.register() puede lanzar DataIntegrityViolationException
    // si un username duplicado llega hasta la BD (por ejemplo, en una condición de carrera).
    // Aunque AuthService ahora valida antes del save(), este handler actúa como
    // segunda línea de defensa para cualquier otra violación de constraint en la BD.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        return buildResponse(
                "VIOLACION_INTEGRIDAD",
                "El recurso ya existe o viola una restricción de la base de datos.",
                HttpStatus.CONFLICT
        );
    }

    // ─── Helper ──────────────────────────────────────────────────────────────

    private ResponseEntity<ErrorResponse> buildResponse(String codigo,
                                                         String mensaje,
                                                         HttpStatus status) {
        ErrorResponse error = ErrorResponse.builder()
                .codigo(codigo)
                .mensaje(mensaje)
                .status(status.value())
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(error, status);
    }
}