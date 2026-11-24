package com.example.p5crud.dto;

import com.example.p5crud.modelo.EstadoAdopcion;
import com.example.p5crud.modelo.SexoAnimal;

import java.time.LocalDate;

/**
 * DTO de salida (solo lectura) para mostrar cada fila en el listado paginado.
 *
 * ¿Por qué un record en lugar de pasar directamente la entidad Animal a la vista?
 * 1. Con spring.jpa.open-in-view=false, la sesión de Hibernate se cierra al salir del servicio.
 *    Si pasáramos la entidad Animal con especie en FetchType.LAZY, Thymeleaf fallaría con
 *    LazyInitializationException al leer animal.getEspecie().getNombre().
 * 2. Al proyectar directamente estos 7 campos desde JPQL, Hibernate ejecuta un único SELECT con JOIN
 *    en lugar de lanzar consultas N+1 por cada fila.
 * 3. Prepara la arquitectura para futuras APIs REST: el mismo Page<AnimalListadoDto> podrá
 *    devolverse como JSON desde un @RestController sin exponer entidades ni sufrir ciclos infinitos.
 */
public record AnimalListadoDto(
		Long id,
		String nombre,
		LocalDate fechaNacimientoAproximada,
		SexoAnimal sexo,
		EstadoAdopcion estadoAdopcion,
		Long especieId,
		String especieNombre
) {
}
