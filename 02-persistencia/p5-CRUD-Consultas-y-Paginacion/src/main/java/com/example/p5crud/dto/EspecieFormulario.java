package com.example.p5crud.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO de entrada para crear nuevas especies desde la vista de gestión de especies.
 */
@Getter
@Setter
@NoArgsConstructor
public class EspecieFormulario {

	@NotBlank(message = "Escribe el nombre de la especie.")
	@Size(max = 60, message = "El nombre no puede superar los 60 caracteres.")
	private String nombre;

	@Size(max = 300, message = "La descripción no puede superar los 300 caracteres.")
	private String descripcion;
}
