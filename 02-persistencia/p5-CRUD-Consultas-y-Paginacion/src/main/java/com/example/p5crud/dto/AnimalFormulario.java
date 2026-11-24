package com.example.p5crud.dto;

import com.example.p5crud.modelo.EstadoAdopcion;
import com.example.p5crud.modelo.SexoAnimal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * DTO de entrada para los formularios de alta y edición de animales.
 *
 * Separar el formulario de la entidad JPA evita que un cliente malintencionado
 * inyecte campos internos (como el id o relaciones completas) mediante el binding HTTP.
 * En lugar de recibir un objeto Especie entero, el <select> envía solo especieId,
 * y el servicio se encarga de resolver la entidad padre en la base de datos.
 */
@Getter
@Setter
@NoArgsConstructor
public class AnimalFormulario {

	@NotBlank(message = "Escribe el nombre del animal.")
	@Size(max = 80, message = "El nombre no puede superar los 80 caracteres.")
	private String nombre;

	/*
	 * @DateTimeFormat garantiza que Spring MVC convierta entre String (formato ISO yyyy-MM-dd
	 * que usa <input type="date"> en HTML5) y java.time.LocalDate al enviar y al pre-rellenar.
	 */
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	@PastOrPresent(message = "La fecha de nacimiento aproximada no puede ser futura.")
	private LocalDate fechaNacimientoAproximada;

	@NotNull(message = "Selecciona el sexo del animal.")
	private SexoAnimal sexo;

	@NotNull(message = "Selecciona el estado de adopción.")
	private EstadoAdopcion estadoAdopcion = EstadoAdopcion.DISPONIBLE;

	@NotNull(message = "Selecciona una especie.")
	private Long especieId;
}
