package com.example.p5crud.modelo;

/**
 * Situación administrativa del animal dentro del refugio.
 * Se almacena como texto en la base de datos mediante @Enumerated(EnumType.STRING).
 */
public enum EstadoAdopcion {
	DISPONIBLE("Disponible"),
	RESERVADO("Reservado"),
	ADOPTADO("Adoptado");

	private final String etiqueta;

	EstadoAdopcion(String etiqueta) {
		this.etiqueta = etiqueta;
	}

	/**
	 * Etiqueta pensada para la interfaz web y badges de estado.
	 */
	public String getEtiqueta() {
		return etiqueta;
	}
}
