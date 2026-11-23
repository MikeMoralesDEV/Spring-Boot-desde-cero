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

	@ManyToOne(optional = false)
	@JoinColumn(name = "especie_id", nullable = false)
	private Especie especie;

	@OneToOne(mappedBy = "animal")
	private ExpedienteVeterinario expedienteVeterinario;

	@OneToMany(mappedBy = "animal")
	private Set<SolicitudAdopcion> solicitudesAdopcion = new HashSet<>();

	@ManyToMany
	@JoinTable(
		name = "animal_etiqueta",
		joinColumns = @JoinColumn(name = "animal_id"),
		inverseJoinColumns = @JoinColumn(name = "etiqueta_id")
	)
	private Set<Etiqueta> etiquetas = new HashSet<>();
}
