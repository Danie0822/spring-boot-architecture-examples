package com.example.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidad JPA — es el MODELO y la entidad de persistencia a la vez.
 * En la arquitectura MVC por capas NO hay separación entre dominio y
 * entidad JPA: las reglas de negocio viven en el servicio (@Service)
 * y esta clase es un contenedor de datos con anotaciones de framework.
 *
 * Contrasta con Clean/Hexagonal, donde la entidad de dominio es un POJO
 * puro y la entidad JPA está en infraestructura como detalle técnico.
 */
@Entity
@Table(name = "categories", schema = "dbo")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 255)
    private String description;

    @Column(nullable = false)
    private boolean active;

    /** Campo añadido para la API v2. */
    @Column(nullable = false)
    @Builder.Default
    private int priority = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /** Bloqueo optimista: evita pisar cambios concurrentes. */
    @Version
    @Column(nullable = false)
    @Builder.Default
    private int version = 0;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
