package com.example.p5crud.repositorio;

import com.example.p5crud.dto.AnimalListadoDto;
import com.example.p5crud.modelo.Animal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositorio Spring Data JPA para Animal.
 *
 * Combina consultas JPQL con proyección a DTO y soporte nativo de paginación/ordenación
 * mediante Pageable y Page<T>.
 */
public interface AnimalRepositorio extends JpaRepository<Animal, Long> {

	/*
	 * Consulta combinada con filtros opcionales y paginación:
	 *
	 * - (:texto IS NULL OR LOWER(a.nombre) LIKE LOWER(CONCAT('%', :texto, '%')))
	 *   Si no hay texto de búsqueda (null), la condición se cumple para todos los animales.
	 *   Si hay texto, busca coincidencia parcial insensible a mayúsculas/minúsculas.
	 *
	 * - (:especieId IS NULL OR e.id = :especieId)
	 *   Si no se selecciona especie en el filtro (null), incluye todas las especies.
	 *
	 * - SELECT new ...AnimalListadoDto(...)
	 *   Proyecta los datos directamente al DTO record en una única consulta SQL con INNER JOIN.
	 *   Spring Data JPA aplica automáticamente la ordenación (ORDER BY) y los límites (LIMIT/OFFSET)
	 *   que llegan dentro del parámetro Pageable.
	 *
	 * - countQuery explícito:
	 *   Para construir Page<T>, Spring Data ejecuta una segunda consulta COUNT(*) que calcula
	 *   el total de resultados y páginas. Definirla explícitamente evita que Hibernate intente
	 *   reescribir la expresión "SELECT new ..." al contar filas.
	 */
	@Query(
			value = """
					SELECT new com.example.p5crud.dto.AnimalListadoDto(
						a.id,
						a.nombre,
						a.fechaNacimientoAproximada,
						a.sexo,
						a.estadoAdopcion,
						e.id,
						e.nombre
					)
					FROM Animal a
					JOIN a.especie e
					WHERE (:texto IS NULL OR LOWER(a.nombre) LIKE LOWER(CONCAT('%', :texto, '%')))
					  AND (:especieId IS NULL OR e.id = :especieId)
					""",
			countQuery = """
					SELECT COUNT(a)
					FROM Animal a
					WHERE (:texto IS NULL OR LOWER(a.nombre) LIKE LOWER(CONCAT('%', :texto, '%')))
					  AND (:especieId IS NULL OR a.especie.id = :especieId)
					"""
	)
	Page<AnimalListadoDto> buscarConFiltros(
			@Param("texto") String texto,
			@Param("especieId") Long especieId,
			Pageable pageable);
}
