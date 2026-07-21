package com.example.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de OpenAPI/Swagger: documentación interactiva de la API.
 * Accesible en http://localhost:8083/swagger-ui.html
 * El esquema 'basicAuth' se referencia en los @SecurityRequirement de cada controlador.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI categoriesApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Categories API (MVC Layered)")
                        .version("1.1.0")
                        .description("CRUD de categorías con arquitectura MVC por capas — v1 y v2"))
                .schemaRequirement("basicAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")
                                .name("basicAuth"));
    }
}
