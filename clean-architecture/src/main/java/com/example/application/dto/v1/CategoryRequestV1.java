package com.example.application.dto.v1;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada de la API **v1**: solo conoce los campos originales.
 * Las anotaciones validan el FORMATO en el borde; el dominio valida las REGLAS.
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
