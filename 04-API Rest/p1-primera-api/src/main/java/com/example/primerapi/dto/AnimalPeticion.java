package com.example.primerapi.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// El cliente envía estos campos, nunca el identificador generado por la base de datos.
public record AnimalPeticion(
        @NotBlank(message = "es obligatorio")
        @Size(max = 80, message = "no puede superar 80 caracteres")
        String nombre,
        @NotBlank(message = "es obligatoria")
        @Size(max = 40, message = "no puede superar 40 caracteres")
        String especie,
        @NotNull(message = "es obligatoria")
        @Min(value = 0, message = "debe estar entre 0 y 100")
        @Max(value = 100, message = "debe estar entre 0 y 100")
        Integer edad) {
}
