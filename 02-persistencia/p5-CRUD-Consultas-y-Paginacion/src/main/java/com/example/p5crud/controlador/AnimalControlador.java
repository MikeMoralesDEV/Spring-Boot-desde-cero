package com.example.p5crud.controlador;

import com.example.p5crud.dto.AnimalFormulario;
import com.example.p5crud.dto.AnimalListadoDto;
import com.example.p5crud.modelo.EstadoAdopcion;
import com.example.p5crud.modelo.SexoAnimal;
import com.example.p5crud.servicio.AnimalServicio;
import com.example.p5crud.servicio.EspecieServicio;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controlador MVC principal para el CRUD relacional de Animal, filtrado y paginación.
 *
 * No contiene lógica de acceso a datos ni bloques try/catch de excepciones de negocio:
 * delega la persistencia en AnimalServicio y los errores (404 / integridad) los maneja
 * de forma centralizada ManejadorGlobalExcepciones.
 */
@Controller
public class AnimalControlador {

	private final AnimalServicio animalServicio;
	private final EspecieServicio especieServicio;

	public AnimalControlador(AnimalServicio animalServicio, EspecieServicio especieServicio) {
		this.animalServicio = animalServicio;
		this.especieServicio = especieServicio;
	}

	/**
	 * Redirige la raíz del sitio al listado principal de animales.
	 */
	@GetMapping("/")
	public String inicio() {
		return "redirect:/animales";
	}

	/**
	 * Muestra el listado paginado, ordenado y filtrado de animales.
	 *
	 * Spring MVC construye automáticamente el objeto Pageable a partir de los parámetros
	 * de la URL (?page=0&size=8&sort=nombre,asc). Si no llegan en la petición,
	 * @PageableDefault aplica los valores por defecto indicados aquí.
	 */
	@GetMapping("/animales")
	public String listar(
			@RequestParam(name = "texto", required = false) String texto,
			@RequestParam(name = "especieId", required = false) Long especieId,
			@RequestParam(name = "creado", defaultValue = "false") boolean creado,
			@RequestParam(name = "actualizado", defaultValue = "false") boolean actualizado,
			@RequestParam(name = "eliminado", defaultValue = "false") boolean eliminado,
			@PageableDefault(size = 8, sort = "nombre", direction = Sort.Direction.ASC) Pageable pageable,
			Model model) {

		String textoLimpio = (texto == null || texto.isBlank()) ? null : texto.trim();
		Page<AnimalListadoDto> pagina = animalServicio.buscarPaginado(textoLimpio, especieId, pageable);

		// Extraemos el criterio de ordenación activo para que la vista pueda pintar flechas
		// y conservar ?sort=campo,dir al cambiar de página.
		Sort.Order ordenActual = pageable.getSort().stream()
				.findFirst()
				.orElse(Sort.Order.asc("nombre"));

		model.addAttribute("pagina", pagina);
		model.addAttribute("especies", especieServicio.listarParaSelector());
		model.addAttribute("texto", textoLimpio);
		model.addAttribute("especieId", especieId);
		model.addAttribute("sortProp", ordenActual.getProperty());
		model.addAttribute("sortDir", ordenActual.getDirection().name().toLowerCase());
		model.addAttribute("sortParam", ordenActual.getProperty() + "," + ordenActual.getDirection().name().toLowerCase());

		if (creado) {
			model.addAttribute("mensajeExito", "Animal registrado en el refugio.");
		} else if (actualizado) {
			model.addAttribute("mensajeExito", "Datos del animal actualizados.");
		} else if (eliminado) {
			model.addAttribute("mensajeExito", "Registro eliminado correctamente.");
		}

		return "animales/lista";
	}

	/**
	 * Muestra el formulario vacío para dar de alta un nuevo animal.
	 */
	@GetMapping("/animales/nuevo")
	public String mostrarFormularioNuevo(Model model) {
		model.addAttribute("animalFormulario", new AnimalFormulario());
		cargarOpcionesFormulario(model, false, null);
		return "animales/formulario";
	}

	/**
	 * Procesa el alta de un animal.
	 *
	 * Si @Valid detecta errores en BindingResult, es IMPRESCINDIBLE volver a cargar
	 * las listas de opciones del <select> (especies, sexos, estados) antes de devolver
	 * la plantilla; de lo contrario los desplegables aparecerían vacíos.
	 */
	@PostMapping("/animales")
	public String crear(
			@Valid @ModelAttribute("animalFormulario") AnimalFormulario formulario,
			BindingResult resultado,
			Model model) {
		if (resultado.hasErrors()) {
			cargarOpcionesFormulario(model, false, null);
			return "animales/formulario";
		}

		animalServicio.crear(formulario);
		// Patrón POST/Redirect/GET: evita reenviar el formulario si el usuario pulsa F5.
		return "redirect:/animales?creado=true";
	}

	/**
	 * Carga los datos actuales de un animal en el formulario para editarlo.
	 * Si el id no existe, el servicio lanza RecursoNoEncontradoException y responde con 404.
	 */
	@GetMapping("/animales/{id}/editar")
	public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
		model.addAttribute("animalFormulario", animalServicio.obtenerParaEditar(id));
		cargarOpcionesFormulario(model, true, id);
		return "animales/formulario";
	}

	/**
	 * Procesa la actualización de un animal existente.
	 */
	@PostMapping("/animales/{id}/editar")
	public String actualizar(
			@PathVariable Long id,
			@Valid @ModelAttribute("animalFormulario") AnimalFormulario formulario,
			BindingResult resultado,
			Model model) {
		if (resultado.hasErrors()) {
			cargarOpcionesFormulario(model, true, id);
			return "animales/formulario";
		}

		animalServicio.actualizar(id, formulario);
		return "redirect:/animales?actualizado=true";
	}

	/**
	 * Elimina un animal mediante petición POST y redirige al listado.
	 */
	@PostMapping("/animales/{id}/eliminar")
	public String eliminar(@PathVariable Long id) {
		animalServicio.eliminar(id);
		return "redirect:/animales?eliminado=true";
	}

	/**
	 * Centraliza los datos auxiliares necesarios tanto al abrir el formulario como al
	 * re-renderizarlo tras un fallo de validación.
	 */
	private void cargarOpcionesFormulario(Model model, boolean modoEdicion, Long animalId) {
		model.addAttribute("especies", especieServicio.listarParaSelector());
		model.addAttribute("sexos", SexoAnimal.values());
		model.addAttribute("estados", EstadoAdopcion.values());
		model.addAttribute("modoEdicion", modoEdicion);
		model.addAttribute("animalId", animalId);
	}
}
