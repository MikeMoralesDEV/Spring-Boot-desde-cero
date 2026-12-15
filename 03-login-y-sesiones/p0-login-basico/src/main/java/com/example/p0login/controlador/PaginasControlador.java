package com.example.p0login.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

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
	public String privado() {
		return "privado";
	}
}
