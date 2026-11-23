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
 * Clasificación de los animales atendidos por el refugio.
 *
 * Especie es el lado inverso de la relación uno-a-muchos: la clave foránea
 * se guarda en Animal, por eso mappedBy apunta al atributo "especie".
 */
@Entity
@Table(name = "especie")
@Getter
@Setter
@NoArgsConstructor
public class Especie {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 60)
	private String nombre;

	@Column(length = 300)
	private String descripcion;

	// Relación uno-a-muchos con Animal. Especie es el lado inverso de la relación, por eso mappedBy apunta al atributo "especie" de Animal.
	@OneToMany(mappedBy = "especie")
	private Set<Animal> animales = new HashSet<>();
}
