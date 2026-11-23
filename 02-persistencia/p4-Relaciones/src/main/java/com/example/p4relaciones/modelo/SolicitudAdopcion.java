package com.example.p4relaciones.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Entidad intermedia para la relación entre adoptantes y animales.
 *
 * Al tener fecha y estado propios, la relación muchos-a-muchos se representa
 * con una entidad. Esta entidad es propietaria de sus dos claves foráneas.
 */
@Entity
@Table(
	name = "solicitud_adopcion",
	uniqueConstraints = @UniqueConstraint(
		name = "uk_solicitud_adoptante_animal",
		columnNames = {"adoptante_id", "animal_id"}
	)
)
@Getter
@Setter
@NoArgsConstructor
public class SolicitudAdopcion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private LocalDate fecha;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private EstadoSolicitud estado;

	// Relación muchos-a-uno con Adoptante. SolicitudAdopcion es el propietario de la relación, por eso se define la columna de unión.
	@ManyToOne(optional = false)
	@JoinColumn(name = "adoptante_id", nullable = false)
	private Adoptante adoptante; // Clave foránea que apunta a la tabla adoptante

	// Relación muchos-a-uno con Animal. SolicitudAdopcion es el propietario de la relación, por eso se define la columna de unión.
	@ManyToOne(optional = false)
	@JoinColumn(name = "animal_id", nullable = false)
	private Animal animal; // Clave foránea que apunta a la tabla animal
}
