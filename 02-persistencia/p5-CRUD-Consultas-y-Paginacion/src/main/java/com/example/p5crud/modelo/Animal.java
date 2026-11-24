package com.example.p5crud.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Entidad hija de la relación muchos-a-uno con Especie.
 *
 * Continúa el dominio iniciado en P4 (refugio de animales), ahora conectado a
 * MariaDB/MySQL y con operaciones CRUD completas, filtrado y paginación.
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

	/*
	 * EnumType.STRING guarda el nombre del enum ("HEMBRA", "MACHO"...) en lugar de
	 * su índice numérico, evitando corrupción lógica si en el futuro se reordenan valores.
	 */
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private SexoAnimal sexo;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private EstadoAdopcion estadoAdopcion;

	/*
	 * Lado propietario de la relación N:1: Animal contiene la clave foránea especie_id.
	 *
	 * Por defecto, @ManyToOne usa FetchType.EAGER en JPA. Aquí configuramos explícitamente
	 * FetchType.LAZY (buena práctica recomendada) para no traer automáticamente toda la
	 * especie cuando no se necesite. Como además tenemos spring.jpa.open-in-view=false,
	 * si intentáramos acceder a animal.getEspecie() fuera del servicio sin haberlo cargado
	 * o proyectado antes, Hibernate lanzaría LazyInitializationException.
	 */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "especie_id", nullable = false)
	private Especie especie;
}
