package com.tecnm.merida.videogame_store_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@io.swagger.v3.oas.annotations.security.SecurityScheme(
        name = "bearerAuth",
        type = io.swagger.v3.oas.annotations.enums.SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Inicia sesion en /auth/login y pega solamente el token, sin el prefijo Bearer."
)
@SpringBootApplication
public class MarketBackend263Application {

	public static void main(String[] args) {
		SpringApplication.run(MarketBackend263Application.class, args);
	}

}
