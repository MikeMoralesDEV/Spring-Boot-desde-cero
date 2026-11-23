package com.example.pruebas.repositorio;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import com.example.pruebas.modelo.Libro;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pruebas de persistencia: se utiliza el repositorio real y una base H2.
 *
 * @DataJpaTest configura JPA para pruebas, crea el esquema y revierte los
 * cambios al terminar cada método para que las pruebas queden aisladas.
 */
@DataJpaTest
class LibroRepositorioTests {

	@Autowired
	private LibroRepositorio libroRepositorio;

	@Test
	void guardarLibro_asignaIdYPermiteRecuperarlo() {
		// Arrange: preparamos un objeto Java con valores conocidos.
		Libro libro = new Libro(
				"El camino de las estrellas",
				"María Sol",
				240,
				new BigDecimal("19.90"));

		// Act: save persiste la entidad; flush fuerza el envío del SQL a H2.
		Libro guardado = libroRepositorio.save(libro);
		libroRepositorio.flush();

		// La búsqueda consulta la base y devuelve una entidad reconstruida por JPA.
		Optional<Libro> resultado = libroRepositorio.findById(guardado.getId());

		// Assert: verificamos ID generado y valores que realmente se recuperaron.
		assertThat(guardado.getId()).isNotNull();
		assertThat(resultado).isPresent();
		assertThat(resultado.orElseThrow().getTitulo()).isEqualTo("El camino de las estrellas");
		assertThat(resultado.orElseThrow().getAutor()).isEqualTo("María Sol");
		assertThat(resultado.orElseThrow().getPaginas()).isEqualTo(240);
		assertThat(resultado.orElseThrow().getPrecio()).isEqualByComparingTo("19.90");
	}

	@Test
	void tituloUnico_impideGuardarDosLibrosConElMismoTitulo() {
		libroRepositorio.save(new Libro(
				"Un título irrepetible", "Autora Uno", 100, new BigDecimal("10.00")));
		libroRepositorio.flush();

		// El segundo INSERT viola la restricción UNIQUE declarada en la entidad.
		assertThatThrownBy(() -> {
			libroRepositorio.save(new Libro(
					"Un título irrepetible", "Autor Dos", 150, new BigDecimal("12.00")));
			libroRepositorio.flush();
		}).isInstanceOf(DataIntegrityViolationException.class);
	}
}
