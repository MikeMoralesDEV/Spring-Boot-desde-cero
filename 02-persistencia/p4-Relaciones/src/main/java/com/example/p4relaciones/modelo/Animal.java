package com.example.p4relaciones.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Animal acogido por el refugio.
 *
 * Animal es propietario de la relación con Especie y de la relación muchos-a-
 * muchos con Etiqueta. Las demás relaciones de esta clase son lados inversos.
 */
@Entity
@Table(name = "animal")
@Getter
@Setter
@NoArgsConstructor
public class Animal {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 80)
	private String nombre;

	private LocalDate fechaNacimientoAproximada;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private SexoAnimal sexo;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private EstadoAdopcion estadoAdopcion;

	// Relación muchos-a-uno con Especie. Animal es el propietario de la relación, por eso se define la columna de unión.
	@ManyToOne(optional = false)
	@JoinColumn(name = "especie_id", nullable = false)
	private Especie especie; // Clave foránea que apunta a la tabla especie

	// Relación uno-a-uno con ExpedienteVeterinario. Animal es el lado inverso de la relación, por eso mappedBy apunta al atributo "animal" de ExpedienteVeterinario.
	@OneToOne(mappedBy = "animal")
	private ExpedienteVeterinario expedienteVeterinario;

	// Relación uno-a-muchos con SolicitudAdopcion. Animal es el lado inverso de la relación, por eso mappedBy apunta al atributo "animal" de SolicitudAdopcion.
	@OneToMany(mappedBy = "animal")
	private Set<SolicitudAdopcion> solicitudesAdopcion = new HashSet<>();

	// Relación muchos-a-muchos con Etiqueta. Animal es el propietario de la relación, por eso se define la tabla de unión y las columnas de unión.
	@ManyToMany
	@JoinTable(
		name = "animal_etiqueta",
		joinColumns = @JoinColumn(name = "animal_id"),
		inverseJoinColumns = @JoinColumn(name = "etiqueta_id")
	)
	private Set<Etiqueta> etiquetas = new HashSet<>(); // Tabla resultante de la relación muchos-a-muchos entre Animal y Etiqueta
}
