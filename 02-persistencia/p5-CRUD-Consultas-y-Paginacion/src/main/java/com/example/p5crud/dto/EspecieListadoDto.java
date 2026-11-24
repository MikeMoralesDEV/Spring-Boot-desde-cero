package com.example.p5crud.dto;

/**
 * DTO de salida para mostrar cada especie junto al número de animales asociados.
 * Permite al alumnado identificar qué especies tienen hijos (y fallarán al borrarse
 * por integridad referencial) frente a las especies vacías que sí pueden eliminarse.
 */
public record EspecieListadoDto(
		Long id,
		String nombre,
		String descripcion,
		long totalAnimales
) {
}
