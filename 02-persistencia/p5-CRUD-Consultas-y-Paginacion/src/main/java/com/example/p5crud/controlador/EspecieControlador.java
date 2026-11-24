package com.example.p5crud.controlador;

import com.example.p5crud.dto.EspecieFormulario;
import com.example.p5crud.servicio.EspecieServicio;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controlador MVC para gestionar las especies (entidad padre).
 *
 * Permite consultar cuántas mascotas pertenecen a cada especie, crear nuevas
 * especies y probar el borrado:
 * - Si la especie no tiene animales (ej. "Tortuga"), se elimina sin problemas.
 * - Si tiene animales asociados, la base de datos lanza una violación de integridad
 *   referencial que captura ManejadorGlobalExcepciones (@ControllerAdvice).
 */
@Controller
@RequestMapping("/especies")
public class EspecieControlador {

	private final EspecieServicio especieServicio;

	public EspecieControlador(EspecieServicio especieServicio) {
		this.especieServicio = especieServicio;
	}

	@GetMapping
	public String listar(
			@RequestParam(name = "creada", defaultValue = "false") boolean creada,
			@RequestParam(name = "eliminada", defaultValue = "false") boolean eliminada,
			Model model) {
		model.addAttribute("especies", especieServicio.listarConRecuento());
		model.addAttribute("especieFormulario", new EspecieFormulario());
		if (creada) {
			model.addAttribute("mensajeExito", "Especie registrada correctamente.");
		} else if (eliminada) {
			model.addAttribute("mensajeExito", "Especie eliminada correctamente.");
		}
		return "especies/lista";
	}

	@PostMapping
	public String crear(
			@Valid @ModelAttribute("especieFormulario") EspecieFormulario formulario,
			BindingResult resultado,
			Model model) {
		if (!resultado.hasFieldErrors("nombre") && especieServicio.existePorNombre(formulario.getNombre())) {
			resultado.rejectValue("nombre", "duplicado", "Ya existe una especie con ese nombre.");
		}

		if (resultado.hasErrors()) {
			// Volvemos a cargar la tabla porque al devolver la vista directamente no hay redirect.
			model.addAttribute("especies", especieServicio.listarConRecuento());
			return "especies/lista";
		}

		especieServicio.crear(formulario);
		return "redirect:/especies?creada=true";
	}

	/**
	 * El borrado siempre debe ir por POST (nunca por GET) para evitar eliminaciones
	 * accidentales al navegar o precargar enlaces.
	 */
	@PostMapping("/{id}/eliminar")
	public String eliminar(@PathVariable Long id) {
		especieServicio.eliminar(id);
		return "redirect:/especies?eliminada=true";
	}
}
