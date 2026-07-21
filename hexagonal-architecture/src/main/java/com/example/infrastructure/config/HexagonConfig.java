package com.example.infrastructure.config;

import com.example.application.service.CategoryService;
import com.example.domain.port.in.ManageCategoryUseCase;
import com.example.domain.port.out.CategoryRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración del hexágono: conecta puertos con adaptadores.
 *
 * El servicio de aplicación NO lleva @Service a propósito: se registra
 * aquí como bean para que el hexágono permanezca 100% libre de Spring.
 * Los adaptadores (REST v1, REST v2, JPA) se enchufan a los puertos
 * por inyección de interfaces.
 */
@Configuration
public class HexagonConfig {

    @Bean
    public ManageCategoryUseCase manageCategoryUseCase(CategoryRepositoryPort categoryRepositoryPort) {
        return new CategoryService(categoryRepositoryPort);
    }
}
