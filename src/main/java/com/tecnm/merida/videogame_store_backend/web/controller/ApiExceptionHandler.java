package com.tecnm.merida.videogame_store_backend.web.controller;

import com.tecnm.merida.videogame_store_backend.domain.exception.ApiException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
@RestControllerAdvice(assignableTypes = {AuthController.class, ClientController.class})
public class ApiExceptionHandler {
    public record ApiError(int status, String message) {}
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiError> api(ApiException ex) { return ResponseEntity.status(ex.getStatus()).body(new ApiError(ex.getStatus(), ex.getMessage())); }
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiError> login(BadCredentialsException ex) {
        return ResponseEntity.status(401).body(new ApiError(401, "Credenciales incorrectas."));
    }
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiError> invalid(Exception ex) {
        return ResponseEntity.badRequest().body(new ApiError(400, "JSON o identificador invalido. Revisa los campos y sus tipos."));
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> conflict(DataIntegrityViolationException ex) {
        return ResponseEntity.status(409).body(new ApiError(409, "Conflicto de datos: el registro esta duplicado o tiene relaciones que impiden la operacion."));
    }
}
