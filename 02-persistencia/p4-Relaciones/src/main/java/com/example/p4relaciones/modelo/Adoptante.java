package com.example.p4relaciones.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Persona que presenta solicitudes para adoptar animales.
 *
 * La asociación con Animal tiene datos propios y se modela mediante
 * SolicitudAdopcion, no como una relación muchos-a-muchos directa.
 */
@Entity
@Table(name = "adoptante")
@Getter
@Setter
@NoArgsConstructor
public class Adoptante {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 100)
	private String nombre;

	@Column(nullable = false, unique = true, length = 160)
	private String correo;

	@Column(length = 30)
	private String telefono;

	// Relación uno-a-muchos con SolicitudAdopcion. Adoptante es el lado inverso de la relación, por eso mappedBy apunta al atributo "adoptante" de SolicitudAdopcion.
	@OneToMany(mappedBy = "adoptante")
	private Set<SolicitudAdopcion> solicitudes = new HashSet<>();
}
