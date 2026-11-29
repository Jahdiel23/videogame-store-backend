package com.tecnm.merida.videogame_store_backend;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
@RestController
@Tag(name = "Health", description = "Comprobacion de acceso autenticado")
@SecurityRequirement(name = "bearerAuth")
public class HelloWorldController {
    @GetMapping("/saludo")
    @Operation(summary = "Comprobar acceso con token")
    @ApiResponse(responseCode = "200", description = "Acceso autenticado")
    @ApiResponse(responseCode = "401", description = "Token ausente, invalido o expirado")
    @ApiResponse(responseCode = "403", description = "Acceso denegado")
    public String helloWorld() { return "Videogame Store API funcionando"; }
}
