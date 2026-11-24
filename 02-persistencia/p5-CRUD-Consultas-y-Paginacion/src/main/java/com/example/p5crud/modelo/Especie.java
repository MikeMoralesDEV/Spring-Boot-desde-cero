package com.example.p5crud.modelo;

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
 * Entidad padre de la relación uno-a-muchos con Animal.
 *
 * Representa una especie o categoría zoológica del refugio (Perro, Gato, Conejo...).
 * No usamos @Data de Lombok porque genera equals/hashCode/toString sobre colecciones
 * y puede provocar recursión infinita o errores al comparar entidades sin id.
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

	/*
	 * Lado inverso de la relación 1:N.
	 * mappedBy = "especie" indica que la clave foránea (especie_id) está en Animal.
	 * No declaramos CascadeType.REMOVE ni orphanRemoval de forma intencionada:
	 * así la base de datos protege la integridad referencial e impide borrar una
	 * especie que todavía tenga animales asociados, lanzando DataIntegrityViolationException.
	 */
	@OneToMany(mappedBy = "especie")
	private Set<Animal> animales = new HashSet<>();
}
