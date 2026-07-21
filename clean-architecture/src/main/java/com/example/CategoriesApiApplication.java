package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de Categories API (Clean Architecture).
 * Spring Boot es un DETALLE de infraestructura: el dominio no depende de él.
 */
@SpringBootApplication
public class CategoriesApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CategoriesApiApplication.class, args);
    }
}
