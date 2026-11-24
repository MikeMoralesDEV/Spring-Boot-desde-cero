package com.example.p5crud.servicio;

import com.example.p5crud.dto.AnimalFormulario;
import com.example.p5crud.dto.AnimalListadoDto;
import com.example.p5crud.excepcion.RecursoNoEncontradoException;
import com.example.p5crud.modelo.Animal;
import com.example.p5crud.modelo.Especie;
import com.example.p5crud.repositorio.AnimalRepositorio;
import com.example.p5crud.repositorio.EspecieRepositorio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Capa de servicio para el CRUD relacional de Animal y sus búsquedas paginadas.
 *
 * @Transactional(readOnly = true) a nivel de clase delimita las consultas en una
 * transacción de solo lectura. Con spring.jpa.open-in-view=false, la sesión de
 * Hibernate vive únicamente mientras se ejecuta el método del servicio.
 * Por eso es fundamental que:
 * - El listado devuelva Page<AnimalListadoDto> (ya con el nombre de especie resuelto).
 * - La carga para editar lea animal.getEspecie().getId() dentro de la transacción
 *   y devuelva un DTO AnimalFormulario desacoplado de Hibernate.
 */
@Service
@Transactional(readOnly = true)
public class AnimalServicio {

	private final AnimalRepositorio animalRepositorio;
	private final EspecieRepositorio especieRepositorio;

	public AnimalServicio(AnimalRepositorio animalRepositorio, EspecieRepositorio especieRepositorio) {
		this.animalRepositorio = animalRepositorio;
		this.especieRepositorio = especieRepositorio;
	}

	/**
	 * Busca animales aplicando filtros opcionales de texto y especie, junto con
	 * la paginación y ordenación encapsuladas en Pageable.
	 */
	public Page<AnimalListadoDto> buscarPaginado(String texto, Long especieId, Pageable pageable) {
		String textoNormalizado = (texto == null || texto.isBlank()) ? null : texto.trim();
		return animalRepositorio.buscarConFiltros(textoNormalizado, especieId, pageable);
	}

	/**
	 * Carga un animal existente y lo transforma en AnimalFormulario para editarlo.
	 *
	 * Como Animal.especie tiene FetchType.LAZY, acceder a animal.getEspecie().getId()
	 * debe ocurrir aquí dentro, mientras la transacción está abierta.
	 * Si el id no existe, lanza RecursoNoEncontradoException (HTTP 404 en @ControllerAdvice).
	 */
	public AnimalFormulario obtenerParaEditar(Long id) {
		Animal animal = buscarAnimalPorId(id);

		AnimalFormulario formulario = new AnimalFormulario();
		formulario.setNombre(animal.getNombre());
		formulario.setFechaNacimientoAproximada(animal.getFechaNacimientoAproximada());
		formulario.setSexo(animal.getSexo());
		formulario.setEstadoAdopcion(animal.getEstadoAdopcion());
		formulario.setEspecieId(animal.getEspecie().getId());
		return formulario;
	}

	/**
	 * Da de alta un nuevo animal asociándolo a la Especie seleccionada en el <select>.
	 *
	 * @Transactional sobrescribe readOnly = true porque esta operación inserta en BD.
	 */
	@Transactional
	public Animal crear(AnimalFormulario formulario) {
		Especie especie = buscarEspeciePorId(formulario.getEspecieId());
		Animal animal = new Animal();
		aplicarFormulario(animal, formulario, especie);
		return animalRepositorio.save(animal);
	}

	/**
	 * Actualiza un animal existente en la base de datos.
	 *
	 * Al modificar los atributos de una entidad gestionada dentro de @Transactional,
	 * Hibernate detecta los cambios automáticamente (dirty checking) y ejecuta el UPDATE
	 * al confirmar la transacción; save() refuerza la intención de persistencia.
	 */
	@Transactional
	public Animal actualizar(Long id, AnimalFormulario formulario) {
		Animal animal = buscarAnimalPorId(id);
		Especie especie = buscarEspeciePorId(formulario.getEspecieId());
		aplicarFormulario(animal, formulario, especie);
		return animalRepositorio.save(animal);
	}

	/**
	 * Elimina un animal por su id. Si no existe, lanza RecursoNoEncontradoException.
	 */
	@Transactional
	public void eliminar(Long id) {
		Animal animal = buscarAnimalPorId(id);
		animalRepositorio.delete(animal);
	}

	private Animal buscarAnimalPorId(Long id) {
		return animalRepositorio.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException(
						"No se encontró ningún animal con el identificador " + id + "."));
	}

	private Especie buscarEspeciePorId(Long especieId) {
		return especieRepositorio.findById(especieId)
				.orElseThrow(() -> new RecursoNoEncontradoException(
						"La especie seleccionada (id " + especieId + ") no existe."));
	}

	private void aplicarFormulario(Animal animal, AnimalFormulario formulario, Especie especie) {
		animal.setNombre(formulario.getNombre().trim());
		animal.setFechaNacimientoAproximada(formulario.getFechaNacimientoAproximada());
		animal.setSexo(formulario.getSexo());
		animal.setEstadoAdopcion(formulario.getEstadoAdopcion());
		animal.setEspecie(especie);
	}
}
