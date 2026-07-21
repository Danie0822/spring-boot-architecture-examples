package com.example.infrastructure.config;

import com.example.application.service.CategoryService;
import com.example.domain.repository.CategoryRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wiring manual del servicio de aplicación.
 *
 * Decisión deliberada de Clean Architecture: las clases de application/
 * NO llevan @Service/@Component. El núcleo ignora a Spring por completo
 * y aquí (infraestructura) es donde se conectan las piezas.
 */
@Configuration
public class ApplicationConfig {

    @Bean
    public CategoryService categoryService(CategoryRepository categoryRepository) {
        return new CategoryService(categoryRepository);
    }
}
