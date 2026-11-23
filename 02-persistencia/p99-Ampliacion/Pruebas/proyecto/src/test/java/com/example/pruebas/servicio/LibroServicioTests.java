package com.example.pruebas.servicio;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.pruebas.modelo.Libro;
import com.example.pruebas.repositorio.LibroRepositorio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Prueba unitaria: el repositorio se reemplaza por un mock de Mockito.
 *
 * Esta prueba verifica la colaboración del servicio, no la conexión ni el
 * mapeo JPA. Compárala con LibroRepositorioTests.
 */
@ExtendWith(MockitoExtension.class)
class LibroServicioTests {

	@Mock
	private LibroRepositorio libroRepositorio;

	@InjectMocks
	private LibroServicio libroServicio;

	@Test
	void registrar_delegaElGuardadoEnElRepositorio() {
		Libro entrada = new Libro("Libro de prueba", "A. Ejemplo", 80, new BigDecimal("8.50"));
		Libro persistido = new Libro("Libro de prueba", "A. Ejemplo", 80, new BigDecimal("8.50"));
		when(libroRepositorio.save(entrada)).thenReturn(persistido);

		Libro resultado = libroServicio.registrar(entrada);

		assertThat(resultado).isSameAs(persistido);
		verify(libroRepositorio).save(entrada);
	}
}
