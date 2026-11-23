package com.example.p4relaciones.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Característica reutilizable que puede aplicarse a varios animales.
 *
 * Es el lado inverso de la relación muchos-a-muchos; la tabla de unión la
 * declara Animal, su lado propietario.
 */
@Entity
@Table(name = "etiqueta")
@Getter
@Setter
@NoArgsConstructor
public class Etiqueta {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 40)
	private String nombre;

	// Relación muchos-a-muchos con Animal. Etiqueta es el lado inverso de la relación, por eso mappedBy apunta al atributo "etiquetas" de Animal.
	@ManyToMany(mappedBy = "etiquetas")
	private Set<Animal> animales = new HashSet<>();
}
