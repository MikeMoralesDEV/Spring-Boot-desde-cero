package com.example.p4relaciones.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Información veterinaria asociada a un único animal.
 *
 * Esta entidad es propietaria de la relación uno-a-uno: la clave foránea única
 * se almacena aquí, en la columna animal_id.
 */
@Entity
@Table(name = "expediente_veterinario")
@Getter
@Setter
@NoArgsConstructor
public class ExpedienteVeterinario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private LocalDate fechaApertura;

	@Column(length = 1000)
	private String observaciones;

	@Column(nullable = false)
	private boolean necesidadesEspeciales;

	// Relación uno-a-uno con Animal. ExpedienteVeterinario es el propietario de la relación, por eso se define la columna de unión.
	@OneToOne(optional = false)
	@JoinColumn(name = "animal_id", nullable = false, unique = true)
	private Animal animal; // Clave foránea que apunta a la tabla animal
}
