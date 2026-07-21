package com.example.domain.model;

import com.example.domain.exception.DomainValidationException;

import java.time.LocalDateTime;

/**
 * Entidad de dominio Category — círculo INTERNO de Clean Architecture.
 *
 * POJO puro: cero anotaciones de frameworks (sin JPA, sin Jackson, sin Spring).
 * Las invariantes se protegen aquí: es imposible construir una Category inválida.
 *
 * Nota de versionamiento: el campo 'priority' nació con la API v2.
 * El dominio lo soporta con un valor por defecto, así la API v1 sigue funcionando.
 */
public class Category {

    /** Valor por defecto de priority para todo lo creado desde la API v1. */
    public static final int DEFAULT_PRIORITY = 0;

    private final Long id;               // null hasta que la persistencia asigne identidad
    private final String name;
    private final String description;
    private final boolean active;
    private final int priority;          // campo añadido en la versión v2 de la API
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    private Category(Long id, String name, String description, boolean active, int priority,
                     LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.active = active;
        this.priority = priority;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** Factory estilo API v1: sin priority (se aplica el valor por defecto). */
    public static Category create(String name, String description) {
        return create(name, description, DEFAULT_PRIORITY);
    }

    /** Factory estilo API v2: incluye el nuevo campo priority. */
    public static Category create(String name, String description, int priority) {
        validate(name, description, priority);
        return new Category(null, name.trim(), description, true, priority, null, null);
    }

    /** Factory para RECONSTITUIR una categoría desde la persistencia (ya validada). */
    public static Category reconstitute(Long id, String name, String description, boolean active,
                                        int priority, LocalDateTime createdAt, LocalDateTime updatedAt) {
        return new Category(id, name, description, active, priority, createdAt, updatedAt);
    }

    /** Actualización estilo v1: conserva la prioridad actual (v1 no conoce ese campo). */
    public Category withUpdates(String name, String description, boolean active) {
        return withUpdates(name, description, active, this.priority);
    }

    /** Actualización estilo v2: permite cambiar también la prioridad. Devuelve una copia. */
    public Category withUpdates(String name, String description, boolean active, int priority) {
        validate(name, description, priority);
        return new Category(this.id, name.trim(), description, active, priority,
                this.createdAt, LocalDateTime.now());
    }

    /** Invariantes del dominio: se ejecutan en TODA creación o modificación. */
    private static void validate(String name, String description, int priority) {
        if (name == null || name.isBlank()) {
            throw new DomainValidationException("El nombre es obligatorio");
        }
        if (name.length() > 100) {
            throw new DomainValidationException("El nombre no puede exceder 100 caracteres");
        }
        if (description != null && description.length() > 255) {
            throw new DomainValidationException("La descripción no puede exceder 255 caracteres");
        }
        if (priority < 0) {
            throw new DomainValidationException("La prioridad no puede ser negativa");
        }
    }

    // Getters (sin setters: la entidad es inmutable, los cambios generan copias)
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isActive() { return active; }
    public int getPriority() { return priority; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
