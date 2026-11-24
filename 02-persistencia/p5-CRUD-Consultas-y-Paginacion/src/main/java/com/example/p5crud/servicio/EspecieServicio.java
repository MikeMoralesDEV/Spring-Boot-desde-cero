package com.example.p5crud.servicio;

import com.example.p5crud.dto.EspecieFormulario;
import com.example.p5crud.dto.EspecieListadoDto;
import com.example.p5crud.excepcion.RecursoNoEncontradoException;
import com.example.p5crud.modelo.Especie;
import com.example.p5crud.repositorio.EspecieRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Capa de servicio para gestionar especies (entidad padre).
 *
 * Centraliza las transacciones (@Transactional) y las comprobaciones previas
 * antes de delegar en el repositorio.
 */
@Service
@Transactional(readOnly = true)
public class EspecieServicio {

	private final EspecieRepositorio especieRepositorio;

	public EspecieServicio(EspecieRepositorio especieRepositorio) {
		this.especieRepositorio = especieRepositorio;
	}

	/**
	 * Devuelve todas las especies ordenadas por nombre para rellenar <select>.
	 */
	public List<Especie> listarParaSelector() {
		return especieRepositorio.findAllByOrderByNombreAsc();
	}

	/**
	 * Devuelve el listado de especies junto al número de animales asociados a cada una.
	 */
	public List<EspecieListadoDto> listarConRecuento() {
		return especieRepositorio.listarConRecuentoAnimales();
	}

	/**
	 * Comprueba si ya existe una especie con el mismo nombre (ignorando mayúsculas).
	 */
	public boolean existePorNombre(String nombre) {
		if (nombre == null || nombre.isBlank()) {
			return false;
		}
		return especieRepositorio.existsByNombreIgnoreCase(nombre.trim());
	}

	/**
	 * Crea y persiste una nueva especie dentro de una transacción de escritura.
	 */
	@Transactional
	public Especie crear(EspecieFormulario formulario) {
		Especie especie = new Especie();
		especie.setNombre(formulario.getNombre().trim());
		String descripcion = formulario.getDescripcion();
		especie.setDescripcion(descripcion == null || descripcion.isBlank() ? null : descripcion.trim());
		return especieRepositorio.save(especie);
	}

	/**
	 * Elimina una especie por su identificador.
	 *
	 * Si el id no existe, lanza RecursoNoEncontradoException (HTTP 404).
	 * Si la especie tiene animales asociados en la tabla animal, MariaDB/MySQL
	 * rechazará el DELETE por la clave foránea fk_animal_especie.
	 *
	 * Llamamos a flush() para forzar el envío inmediato del SQL DELETE dentro
	 * de este método, en lugar de esperar al cierre de la transacción, dejando
	 * claro dónde se produce la DataIntegrityViolationException que captura @ControllerAdvice.
	 */
	@Transactional
	public void eliminar(Long id) {
		Especie especie = especieRepositorio.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException(
						"No se encontró ninguna especie con el identificador " + id + "."));

		especieRepositorio.delete(especie);
		especieRepositorio.flush();
	}
}
