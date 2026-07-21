package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de Categories API (Arquitectura MVC por Capas).
 * Spring Boot con @RestController → @Service → @Repository → DB.
 * Sin migraciones Flyway: el esquema lo genera Hibernate con 'update'.
 */
@SpringBootApplication
public class CategoriesApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CategoriesApiApplication.class, args);
    }
}
