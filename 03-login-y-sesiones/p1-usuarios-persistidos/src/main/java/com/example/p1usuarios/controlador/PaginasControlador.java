package com.example.p1usuarios.controlador;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.p1usuarios.seguridad.UsuarioPrincipal;

@Controller
public class PaginasControlador {

	@GetMapping("/")
	public String inicio() {
		return "inicio";
	}

	@GetMapping("/login")
	public String login() {
		return "login";
	}

	@GetMapping("/privado")
	public String privado(@AuthenticationPrincipal UsuarioPrincipal usuario, Model modelo) {
		// Spring Security obtiene el principal de la sesión autenticada y lo inyecta en este parámetro.
		modelo.addAttribute("nombreVisible", usuario.getNombreVisible());
		return "privado";
	}
}
