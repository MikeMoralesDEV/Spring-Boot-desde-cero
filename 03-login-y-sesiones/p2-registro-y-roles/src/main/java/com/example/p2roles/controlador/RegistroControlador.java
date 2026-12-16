package com.example.p2roles.controlador;

import java.nio.charset.StandardCharsets;
import com.example.p2roles.dto.RegistroFormulario;
import com.example.p2roles.servicio.ServicioUsuarios;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

// A diferencia del POST /login, que procesa Spring Security, el registro
// público sí necesita un controlador propio: todavía no existe una cuenta.
@Controller
public class RegistroControlador {
	private final ServicioUsuarios servicioUsuarios;

	public RegistroControlador(ServicioUsuarios servicioUsuarios) {
		this.servicioUsuarios = servicioUsuarios;
	}

	@GetMapping("/registro")
	public String formulario(Model model) {
		// Thymeleaf enlaza este objeto vacío con th:object y th:field en registro.html.
		model.addAttribute("registro", new RegistroFormulario());
		return "registro";
	}

	@PostMapping("/registro")
	public String registrar(@Valid @ModelAttribute("registro") RegistroFormulario formulario, BindingResult resultado) {
		// @ModelAttribute recoge los campos enviados y @Valid aplica las reglas del DTO.
		// BindingResult debe ir justo después del objeto validado: así podemos mostrar
		// los errores en el formulario en vez de interrumpir la petición.

		// @Size mide caracteres, pero BCrypt tiene un límite de 72 bytes. En UTF-8
		// algunos caracteres ocupan más de un byte (por ejemplo, "á" ocupa dos).
		// rejectValue añade un error al mismo BindingResult que usa Thymeleaf.
		if (formulario.getContrasena() != null
				&& formulario.getContrasena().getBytes(StandardCharsets.UTF_8).length > 72) {
			resultado.rejectValue("contrasena", "bytes", "La contraseña no puede superar 72 bytes UTF-8.");
		}
		// Avisamos si el nombre ya está ocupado; la restricción única de la base
		// sigue siendo necesaria porque dos registros pueden llegar a la vez.
		if (formulario.getNombreUsuario() != null && servicioUsuarios.existe(formulario.getNombreUsuario())) {
			resultado.rejectValue("nombreUsuario", "duplicado", "Ese nombre de usuario ya existe.");
		}
		if (resultado.hasErrors()) {
			// Conservamos los demás campos para corregirlos, pero no devolvemos
			// la contraseña al navegador. No se ha guardado ningún usuario.
			formulario.setContrasena(null);
			return "registro";
		}
		try {
			// El servicio crea el usuario, calcula el hash y decide el rol.
			servicioUsuarios.registrar(formulario);
		} catch (DataIntegrityViolationException ex) {
			// Si otro registro ocupó el nombre tras la comprobación previa, la
			// restricción de BD rechaza la inserción. Tras revertirse la transacción
			// del servicio, comprobamos de nuevo y mostramos el error en el campo.
			// Si el fallo no corresponde a ese duplicado, lo propagamos: no sería
			// correcto ocultar otro problema de integridad como si fuera el nombre.
			if (!servicioUsuarios.existe(formulario.getNombreUsuario())) {
				throw ex;
			}
			resultado.rejectValue("nombreUsuario", "duplicado", "Ese nombre de usuario ya existe.");
			formulario.setContrasena(null);
			return "registro";
		}
		// POST/Redirect/GET: al recargar el login no se repite el registro.
		// El parámetro permite mostrar un aviso; no inicia sesión automáticamente.
		return "redirect:/login?registro";
	}
}
