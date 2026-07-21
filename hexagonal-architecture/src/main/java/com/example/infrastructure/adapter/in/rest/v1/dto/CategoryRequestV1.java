package com.example.infrastructure.adapter.in.rest.v1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO propio del adaptador REST **v1**: modela el JSON del contrato original.
 * Vive FUERA del hexágono; se traduce a Commands antes de cruzar el puerto.
 */
public record CategoryRequestV1(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
        String name,

        @Size(max = 255, message = "La descripción no puede exceder 255 caracteres")
        String description,

        Boolean active   // opcional en creación (por defecto true)
) {
}
