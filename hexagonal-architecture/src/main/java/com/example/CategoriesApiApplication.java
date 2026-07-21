package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de Categories API (Arquitectura Hexagonal).
 * Spring Boot es un ADAPTADOR más: el hexágono (domain + application) no depende de él.
 */
@SpringBootApplication
public class CategoriesApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CategoriesApiApplication.class, args);
    }
}
