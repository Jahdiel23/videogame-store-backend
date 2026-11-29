package com.tecnm.merida.videogame_store_backend;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI storeOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Videogame Store API")
                .version("1.0.0")
                .description("Catalogos de consolas y videojuegos, clientes y compras con detalles. "
                        + "Inicia sesion, copia el token y utiliza Authorize. Las operaciones protegidas requieren JWT."));
    }
}
