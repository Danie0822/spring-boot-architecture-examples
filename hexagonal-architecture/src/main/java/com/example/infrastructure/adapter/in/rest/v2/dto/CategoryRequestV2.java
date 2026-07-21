package com.example.infrastructure.adapter.in.rest.v2.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO propio del adaptador REST **v2**: añade el campo 'priority'.
 * Coexiste con v1: cada versión es un adaptador independiente con sus DTOs.
 */
public record CategoryRequestV2(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
        String name,

        @Size(max = 255, message = "La descripción no puede exceder 255 caracteres")
        String description,

        Boolean active,   // opcional en creación (por defecto true)

        @Min(value = 0, message = "La prioridad no puede ser negativa")
        Integer priority  // opcional: null = usa el valor por defecto (0)
) {
}
