package com.example.p5crud.repositorio;

import com.example.p5crud.dto.EspecieListadoDto;
import com.example.p5crud.modelo.Especie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Repositorio Spring Data JPA para la entidad padre Especie.
 */
public interface EspecieRepositorio extends JpaRepository<Especie, Long> {

	/**
	 * Derived Query: ordena alfabéticamente para poblar los <select> de filtros y formularios.
	 */
	List<Especie> findAllByOrderByNombreAsc();

	/**
	 * Comprueba duplicados sin distinguir mayúsculas/minúsculas antes de insertar.
	 */
	boolean existsByNombreIgnoreCase(String nombre);

	/**
	 * Proyección JPQL con LEFT JOIN para mostrar cada especie y su recuento de animales
	 * sin necesidad de cargar la colección perezosa e.animales.
	 */
	@Query("""
			SELECT new com.example.p5crud.dto.EspecieListadoDto(
				e.id,
				e.nombre,
				e.descripcion,
				COUNT(a.id)
			)
			FROM Especie e
			LEFT JOIN e.animales a
			GROUP BY e.id, e.nombre, e.descripcion
			ORDER BY e.nombre ASC
			""")
	List<EspecieListadoDto> listarConRecuentoAnimales();
}
