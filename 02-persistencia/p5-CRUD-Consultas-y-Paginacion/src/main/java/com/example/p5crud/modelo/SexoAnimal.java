package com.example.p5crud.modelo;

/**
 * Sexo biológico registrado para el animal.
 * Se almacena como texto en la base de datos mediante @Enumerated(EnumType.STRING).
 */
public enum SexoAnimal {
	HEMBRA("Hembra"),
	MACHO("Macho"),
	DESCONOCIDO("Desconocido");

	private final String etiqueta;

	SexoAnimal(String etiqueta) {
		this.etiqueta = etiqueta;
	}

	/**
	 * Nombre legible para mostrar en desplegables y tablas HTML sin exponer constantes en mayúsculas.
	 */
	public String getEtiqueta() {
		return etiqueta;
	}
}
