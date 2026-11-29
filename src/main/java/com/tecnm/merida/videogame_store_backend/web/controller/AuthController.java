package com.tecnm.merida.videogame_store_backend.web.controller;

import com.tecnm.merida.videogame_store_backend.security.AuthService;
import com.tecnm.merida.videogame_store_backend.web.controller.dto.LoginRequest;
import com.tecnm.merida.videogame_store_backend.web.controller.dto.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Obtener un token JWT con correo y contrasena")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service) { this.service = service; }
    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion", description = "Devuelve un JWT valido durante 30 minutos. No requiere un token previo.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
                    {"correoElectronico":"jahdiel@gmail.com","password":"123456"}
                    """))))
    @ApiResponse(responseCode = "200", description = "Token generado")
    @ApiResponse(responseCode = "400", description = "Credenciales incompletas o JSON invalido")
    @ApiResponse(responseCode = "401", description = "Correo o contrasena incorrectos")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(new LoginResponse(service.login(request.getCorreoElectronico(), request.getPassword())));
    }
}
