package com.example.p2roles.controlador;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.p2roles.seguridad.UsuarioPrincipal;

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

	@GetMapping("/encargado")
	public String encargado(@AuthenticationPrincipal UsuarioPrincipal usuario, Model modelo) {
		// La comprobación del rol se hace ANTES de llegar aquí, en SecurityFilterChain.
		// Si accede un trabajador, Spring Security devuelve 403 y no ejecuta este método.
		// Igual que en /privado, el principal procede de la sesión, no de un campo HTML.
		modelo.addAttribute("nombreVisible", usuario.getNombreVisible());
		return "encargado";
	}
}
